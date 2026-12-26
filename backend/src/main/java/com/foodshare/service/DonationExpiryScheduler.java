package com.foodshare.service;

import com.foodshare.entity.Donation;
import com.foodshare.entity.DonationStatus;
import com.foodshare.entity.FoodRequest;
import com.foodshare.entity.RequestStatus;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.FoodRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Component
public class DonationExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(DonationExpiryScheduler.class);

    private final DonationRepository donationRepository;
    private final FoodRequestRepository foodRequestRepository;
    private final NotificationService notificationService;

    public DonationExpiryScheduler(DonationRepository donationRepository,
                                   FoodRequestRepository foodRequestRepository,
                                   NotificationService notificationService) {
        this.donationRepository = donationRepository;
        this.foodRequestRepository = foodRequestRepository;
        this.notificationService = notificationService;
    }

    /**
     * Checks for expired food donations every 60 seconds (60000ms).
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processExpiredDonations() {
        Instant now = Instant.now();
        List<DonationStatus> activeStatuses = Arrays.asList(DonationStatus.AVAILABLE, DonationStatus.REQUESTED);
        List<Donation> expiredDonations = donationRepository.findExpiredDonations(activeStatuses, now);

        if (expiredDonations.isEmpty()) {
            return;
        }

        log.info("Found {} expired donations past safe consumption window. Updating statuses...", expiredDonations.size());

        for (Donation donation : expiredDonations) {
            donation.setStatus(DonationStatus.EXPIRED);
            donation.setUpdatedAt(now);
            donationRepository.save(donation);

            // Cancel any pending requests for this donation
            List<FoodRequest> pendingRequests = foodRequestRepository.findByDonationAndStatus(donation, RequestStatus.PENDING);
            for (FoodRequest req : pendingRequests) {
                req.setStatus(RequestStatus.CANCELLED);
                req.setRespondedAt(now);
                foodRequestRepository.save(req);

                notificationService.createNotification(
                        req.getReceiver(),
                        "Donation Expired",
                        "The donation '" + donation.getTitle() + "' reached its safe-consumption window before fulfillment.",
                        "DONATION_EXPIRED",
                        donation.getId()
                );
            }

            notificationService.createNotification(
                    donation.getDonor(),
                    "Food Expiry Notice",
                    "Your surplus donation '" + donation.getTitle() + "' has passed its safe-consumption time and has been marked EXPIRED.",
                    "DONATION_EXPIRED",
                    donation.getId()
            );
        }
    }
}
