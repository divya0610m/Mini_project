package com.foodshare;

import com.foodshare.dto.DonationRequestDto;
import com.foodshare.dto.DonationResponseDto;
import com.foodshare.dto.FoodRequestDto;
import com.foodshare.dto.FoodRequestResponseDto;
import com.foodshare.dto.TaskStatusUpdateDto;
import com.foodshare.entity.*;
import com.foodshare.exception.InvalidStateTransitionException;
import com.foodshare.exception.UnauthorizedActionException;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.FoodRequestRepository;
import com.foodshare.repository.UserRepository;
import com.foodshare.service.DonationService;
import com.foodshare.service.FoodRequestService;
import com.foodshare.service.VolunteerTaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
public class FoodRequestSeenIntegrationTest {

    @Autowired
    private DonationService donationService;

    @Autowired
    private FoodRequestService foodRequestService;

    @Autowired
    private VolunteerTaskService volunteerTaskService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private FoodRequestRepository foodRequestRepository;

    private User donor;
    private User receiver1;
    private User receiver2;
    private User volunteer;

    @BeforeEach
    public void setupUsers() {
        donor = userRepository.findByEmail("donor@demo.com").orElseThrow();
        receiver1 = userRepository.findByEmail("ngo@demo.com").orElseThrow();
        receiver2 = userRepository.findByEmail("ngo2@demo.com").orElseThrow();
        volunteer = userRepository.findByEmail("volunteer@demo.com").orElseThrow();
    }

    private FoodRequest createDeliveredRequest() {
        // 1. Create donation
        DonationRequestDto createDto = new DonationRequestDto();
        createDto.setTitle("Fresh Pasta Trays");
        createDto.setDescription("Trays of warm pasta");
        createDto.setFoodCategory("Cooked Meals");
        createDto.setQuantityKg(20.0);
        createDto.setEstimatedServings(50);
        createDto.setIsVegetarian(true);
        createDto.setCookedTime(Instant.now().minus(1, ChronoUnit.HOURS));
        createDto.setExpiryTime(Instant.now().plus(6, ChronoUnit.HOURS));
        createDto.setPickupAddress("100 MG Road");
        createDto.setPickupLatitude(12.9716);
        createDto.setPickupLongitude(77.5946);
        createDto.setContactPhone("+91-9876543210");

        DonationResponseDto created = donationService.createDonation(createDto, donor);

        // 2. NGO requests food
        FoodRequestDto reqDto = new FoodRequestDto();
        reqDto.setDonationId(created.getId());
        reqDto.setRequestedServings(50);
        reqDto.setReceiverNotes("Midday shelter meals");
        FoodRequestResponseDto reqRes = foodRequestService.submitRequest(reqDto, receiver1);

        // 3. Donor accepts
        foodRequestService.acceptRequest(reqRes.getId(), donor);

        // 4. Volunteer claims, picks up, delivers
        var taskDto = volunteerTaskService.claimTask(created.getId(), volunteer);

        TaskStatusUpdateDto pickupUpdate = new TaskStatusUpdateDto();
        pickupUpdate.setDeliveryNotes("Picked up safely");
        volunteerTaskService.markPickedUp(taskDto.getId(), pickupUpdate, volunteer);

        TaskStatusUpdateDto deliverUpdate = new TaskStatusUpdateDto();
        deliverUpdate.setDeliveryNotes("Delivered in good condition");
        volunteerTaskService.markDelivered(taskDto.getId(), deliverUpdate, volunteer);

        return foodRequestRepository.findById(reqRes.getId()).orElseThrow();
    }

    @Test
    public void testCompletedAndSeenIsHiddenFromReceiver() {
        FoodRequest req = createDeliveredRequest();

        // Verify it initially appears in the NGO's list
        List<FoodRequestResponseDto> initialList = foodRequestService.getMyRequests(receiver1);
        assertTrue(initialList.stream().anyMatch(r -> r.getId().equals(req.getId())),
                "Delivered request must initially appear in receiver's requests");

        // Mark request as seen
        FoodRequestResponseDto seenResponse = foodRequestService.markRequestAsSeen(req.getId(), receiver1);
        assertTrue(seenResponse.isHiddenForReceiver(), "hiddenForReceiver must be true");
        assertNotNull(seenResponse.getSeenAt(), "seenAt timestamp must be recorded");

        // Verify it disappears from the NGO's active request list
        List<FoodRequestResponseDto> afterSeenList = foodRequestService.getMyRequests(receiver1);
        assertFalse(afterSeenList.stream().anyMatch(r -> r.getId().equals(req.getId())),
                "Delivered request marked as seen must be excluded from receiver's requests list");

        // Entity in database is NOT deleted
        FoodRequest inDb = foodRequestRepository.findById(req.getId()).orElse(null);
        assertNotNull(inDb, "The request record must NOT be deleted from the database");
        assertTrue(inDb.isHiddenForReceiver());
        assertNotNull(inDb.getSeenAt());
    }

    @Test
    public void testNonCompletedRequestCannotBeHidden() {
        // Create an available donation and pending request (NOT DELIVERED)
        DonationRequestDto createDto = new DonationRequestDto();
        createDto.setTitle("Pending Soup Pots");
        createDto.setDescription("Vegetable soup");
        createDto.setFoodCategory("Cooked Meals");
        createDto.setQuantityKg(10.0);
        createDto.setEstimatedServings(25);
        createDto.setIsVegetarian(true);
        createDto.setCookedTime(Instant.now().minus(1, ChronoUnit.HOURS));
        createDto.setExpiryTime(Instant.now().plus(4, ChronoUnit.HOURS));
        createDto.setPickupAddress("MG Road");
        createDto.setPickupLatitude(12.9716);
        createDto.setPickupLongitude(77.5946);
        createDto.setContactPhone("+91-9876543210");

        DonationResponseDto created = donationService.createDonation(createDto, donor);

        FoodRequestDto reqDto = new FoodRequestDto();
        reqDto.setDonationId(created.getId());
        reqDto.setRequestedServings(25);
        reqDto.setReceiverNotes("Need dinner");
        FoodRequestResponseDto reqRes = foodRequestService.submitRequest(reqDto, receiver1);

        // Attempting to hide a non-completed request must throw InvalidStateTransitionException (HTTP 400)
        assertThrows(InvalidStateTransitionException.class, () -> {
            foodRequestService.markRequestAsSeen(reqRes.getId(), receiver1);
        }, "Only completed requests can be dismissed as seen");
    }

    @Test
    public void testAnotherNgoCannotHideRequest() {
        FoodRequest req = createDeliveredRequest();

        // Attempting to hide request with a different NGO user must throw UnauthorizedActionException (HTTP 403)
        assertThrows(UnauthorizedActionException.class, () -> {
            foodRequestService.markRequestAsSeen(req.getId(), receiver2);
        }, "Another NGO must not be allowed to hide this request");
    }

    @Test
    public void testDonorAndAdminViewsStillShowHiddenRequest() {
        FoodRequest req = createDeliveredRequest();

        // NGO marks it as seen
        foodRequestService.markRequestAsSeen(req.getId(), receiver1);

        // Donor view for this donation must still list the request
        List<FoodRequestResponseDto> donorView = foodRequestService.getRequestsForDonation(req.getDonation().getId(), donor);
        assertTrue(donorView.stream().anyMatch(r -> r.getId().equals(req.getId())),
                "Donor view must continue to display the completed request even after receiver hides it");

        // Database repository queries used for analytics and impact must still include it
        assertEquals(1, foodRequestRepository.findByDonation(req.getDonation()).size(),
                "Donation-level requests query must preserve the record");
    }
}
