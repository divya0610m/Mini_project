package com.foodshare;

import com.foodshare.entity.*;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.FoodRequestRepository;
import com.foodshare.repository.UserRepository;
import com.foodshare.service.DonationExpiryScheduler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
public class DonationExpirySchedulerTest {

    @Autowired
    private DonationExpiryScheduler scheduler;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private FoodRequestRepository foodRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testExpiredDonationAutomaticallyTransitions() {
        User donor = userRepository.findByEmail("donor@demo.com").orElseThrow();
        User receiver = userRepository.findByEmail("ngo@demo.com").orElseThrow();

        // Create donation whose expiry time is in the past
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setTitle("Already Spoiled Food");
        donation.setFoodCategory("Cooked Meals");
        donation.setQuantityKg(5.0);
        donation.setIsVegetarian(true);
        donation.setCookedTime(Instant.now().minus(10, ChronoUnit.HOURS));
        donation.setExpiryTime(Instant.now().minus(1, ChronoUnit.HOURS)); // Expired!
        donation.setPickupAddress("Bangalore");
        donation.setPickupLatitude(12.97);
        donation.setPickupLongitude(77.59);
        donation.setStatus(DonationStatus.REQUESTED);
        donation.setContactPhone("1234567890");
        Donation savedDonation = donationRepository.save(donation);

        FoodRequest req = new FoodRequest();
        req.setDonation(savedDonation);
        req.setReceiver(receiver);
        req.setStatus(RequestStatus.PENDING);
        foodRequestRepository.save(req);

        // Run scheduler
        scheduler.processExpiredDonations();

        // Check donation is marked EXPIRED
        Donation refreshedDonation = donationRepository.findById(savedDonation.getId()).orElseThrow();
        assertEquals(DonationStatus.EXPIRED, refreshedDonation.getStatus());

        // Check pending request is marked CANCELLED
        FoodRequest refreshedReq = foodRequestRepository.findById(req.getId()).orElseThrow();
        assertEquals(RequestStatus.CANCELLED, refreshedReq.getStatus());
    }
}
