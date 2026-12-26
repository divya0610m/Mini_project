package com.foodshare;

import com.foodshare.dto.DonationRequestDto;
import com.foodshare.dto.DonationResponseDto;
import com.foodshare.dto.FoodRequestDto;
import com.foodshare.dto.TaskStatusUpdateDto;
import com.foodshare.entity.*;
import com.foodshare.exception.InvalidStateTransitionException;
import com.foodshare.repository.*;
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

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
public class DonationFsmTransitionTest {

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

    private User donor;
    private User receiver;
    private User volunteer;

    @BeforeEach
    public void setupUsers() {
        donor = userRepository.findByEmail("donor@demo.com").orElseThrow();
        receiver = userRepository.findByEmail("ngo@demo.com").orElseThrow();
        volunteer = userRepository.findByEmail("volunteer@demo.com").orElseThrow();
    }

    @Test
    public void testFullLifecycleValidTransitions() {
        // 1. AVAILABLE: Create donation
        DonationRequestDto createDto = new DonationRequestDto();
        createDto.setTitle("Fresh Salad Bowls");
        createDto.setDescription("Healthy tossed salad bowls");
        createDto.setFoodCategory("Produce");
        createDto.setQuantityKg(15.0);
        createDto.setEstimatedServings(30);
        createDto.setIsVegetarian(true);
        createDto.setCookedTime(Instant.now().minus(1, ChronoUnit.HOURS));
        createDto.setExpiryTime(Instant.now().plus(6, ChronoUnit.HOURS));
        createDto.setPickupAddress("100 MG Road");
        createDto.setPickupLatitude(12.9716);
        createDto.setPickupLongitude(77.5946);
        createDto.setContactPhone("+91-9876543210");

        DonationResponseDto created = donationService.createDonation(createDto, donor);
        assertEquals(DonationStatus.AVAILABLE, created.getStatus());

        // 2. REQUESTED: Receiver requests food
        FoodRequestDto reqDto = new FoodRequestDto();
        reqDto.setDonationId(created.getId());
        reqDto.setRequestedServings(30);
        reqDto.setReceiverNotes("Need this for our midday distribution");

        var reqResponse = foodRequestService.submitRequest(reqDto, receiver);
        Donation afterReq = donationRepository.findById(created.getId()).orElseThrow();
        assertEquals(DonationStatus.REQUESTED, afterReq.getStatus());

        // 3. ACCEPTED: Donor accepts NGO request
        foodRequestService.acceptRequest(reqResponse.getId(), donor);
        Donation afterAccept = donationRepository.findById(created.getId()).orElseThrow();
        assertEquals(DonationStatus.ACCEPTED, afterAccept.getStatus());

        // 4. ASSIGNED: Volunteer claims task
        var taskDto = volunteerTaskService.claimTask(created.getId(), volunteer);
        assertEquals(TaskStatus.ASSIGNED, taskDto.getTaskStatus());

        // 5. PICKED_UP: Volunteer marks picked up
        TaskStatusUpdateDto pickupUpdate = new TaskStatusUpdateDto();
        pickupUpdate.setDeliveryNotes("Loaded in vehicle");
        var pickupDto = volunteerTaskService.markPickedUp(taskDto.getId(), pickupUpdate, volunteer);
        assertEquals(TaskStatus.PICKED_UP, pickupDto.getTaskStatus());
        Donation afterPickup = donationRepository.findById(created.getId()).orElseThrow();
        assertEquals(DonationStatus.PICKED_UP, afterPickup.getStatus());

        // 6. DELIVERED: Volunteer marks delivered
        TaskStatusUpdateDto deliverUpdate = new TaskStatusUpdateDto();
        deliverUpdate.setDeliveryNotes("Delivered to shelter manager");
        var deliveredDto = volunteerTaskService.markDelivered(taskDto.getId(), deliverUpdate, volunteer);
        assertEquals(TaskStatus.DELIVERED, deliveredDto.getTaskStatus());
        Donation afterDelivered = donationRepository.findById(created.getId()).orElseThrow();
        assertEquals(DonationStatus.DELIVERED, afterDelivered.getStatus());
    }

    @Test
    public void testCannotCancelAcceptedDonation() {
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setTitle("Cannot Cancel Me");
        donation.setFoodCategory("Cooked Meals");
        donation.setQuantityKg(10.0);
        donation.setIsVegetarian(true);
        donation.setCookedTime(Instant.now());
        donation.setExpiryTime(Instant.now().plus(4, ChronoUnit.HOURS));
        donation.setPickupAddress("Test Address");
        donation.setPickupLatitude(12.9716);
        donation.setPickupLongitude(77.5946);
        donation.setStatus(DonationStatus.ACCEPTED); // Already accepted
        donation.setContactPhone("1234567890");
        Donation saved = donationRepository.save(donation);

        assertThrows(InvalidStateTransitionException.class, () -> {
            donationService.cancelDonation(saved.getId(), donor);
        });
    }
}
