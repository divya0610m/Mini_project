package com.foodshare.service;

import com.foodshare.dto.MatchScoreDto;
import com.foodshare.dto.UserProfileDto;
import com.foodshare.entity.*;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.matching.HaversineDistanceCalculator;
import com.foodshare.matching.MatchingEngine;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.FoodRequestRepository;
import com.foodshare.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final FoodRequestRepository foodRequestRepository;
    private final MatchingEngine matchingEngine;
    private final HaversineDistanceCalculator distanceCalculator;

    public MatchingService(DonationRepository donationRepository,
                           UserRepository userRepository,
                           FoodRequestRepository foodRequestRepository,
                           MatchingEngine matchingEngine,
                           HaversineDistanceCalculator distanceCalculator) {
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
        this.foodRequestRepository = foodRequestRepository;
        this.matchingEngine = matchingEngine;
        this.distanceCalculator = distanceCalculator;
    }

    public List<MatchScoreDto> findBestReceiversForDonation(Long donationId) {
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with id: " + donationId));

        List<User> receivers = userRepository.findByRole(Role.ROLE_RECEIVER);

        return receivers.stream()
                .map(receiver -> {
                    long totalRequests = foodRequestRepository.countByReceiver(receiver);
                    long acceptedRequests = foodRequestRepository.countByReceiverAndStatus(receiver, RequestStatus.ACCEPTED);
                    double reliabilityRatio = totalRequests > 0 ? (double) acceptedRequests / totalRequests : 0.8;
                    return matchingEngine.evaluateMatch(donation, receiver, reliabilityRatio);
                })
                .sorted((m1, m2) -> {
                    if (m1.isEligible() != m2.isEligible()) {
                        return m1.isEligible() ? -1 : 1;
                    }
                    return Double.compare(m2.getTotalScore(), m1.getTotalScore());
                })
                .collect(Collectors.toList());
    }

    public UserProfileDto suggestNearestVolunteer(Long donationId) {
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with id: " + donationId));

        List<User> volunteers = userRepository.findByRole(Role.ROLE_VOLUNTEER);

        if (volunteers.isEmpty()) return null;

        User nearest = volunteers.stream()
                .filter(v -> v.getLatitude() != null && v.getLongitude() != null)
                .min(Comparator.comparingDouble(v -> distanceCalculator.calculateDistance(
                        donation.getPickupLatitude(), donation.getPickupLongitude(),
                        v.getLatitude(), v.getLongitude()
                )))
                .orElse(volunteers.get(0));

        return new UserProfileDto(nearest);
    }
}
