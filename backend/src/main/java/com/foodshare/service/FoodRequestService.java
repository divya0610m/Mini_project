package com.foodshare.service;

import com.foodshare.dto.FoodRequestDto;
import com.foodshare.dto.FoodRequestResponseDto;
import com.foodshare.dto.MatchScoreDto;
import com.foodshare.entity.*;
import com.foodshare.exception.InvalidStateTransitionException;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.exception.UnauthorizedActionException;
import com.foodshare.matching.MatchingEngine;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.FoodRequestRepository;
import com.foodshare.repository.VolunteerTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FoodRequestService {

    private final FoodRequestRepository foodRequestRepository;
    private final DonationRepository donationRepository;
    private final VolunteerTaskRepository volunteerTaskRepository;
    private final MatchingEngine matchingEngine;
    private final NotificationService notificationService;
    private final MatchingService matchingService;

    public FoodRequestService(FoodRequestRepository foodRequestRepository,
                              DonationRepository donationRepository,
                              VolunteerTaskRepository volunteerTaskRepository,
                              MatchingEngine matchingEngine,
                              NotificationService notificationService,
                              MatchingService matchingService) {
        this.foodRequestRepository = foodRequestRepository;
        this.donationRepository = donationRepository;
        this.volunteerTaskRepository = volunteerTaskRepository;
        this.matchingEngine = matchingEngine;
        this.notificationService = notificationService;
        this.matchingService = matchingService;
    }

    @Transactional
    public FoodRequestResponseDto submitRequest(FoodRequestDto dto, User receiver) {
        if (receiver.getRole() != Role.ROLE_RECEIVER) {
            throw new UnauthorizedActionException("Only registered receivers/NGOs can request food");
        }
        if (!receiver.isVerified()) {
            throw new UnauthorizedActionException("Your organization is pending verification by an administrator");
        }

        Donation donation = donationRepository.findById(dto.getDonationId())
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found"));

        if (donation.getStatus() != DonationStatus.AVAILABLE && donation.getStatus() != DonationStatus.REQUESTED) {
            throw new InvalidStateTransitionException("Donation is not available for request. Current status: " + donation.getStatus());
        }

        // Prevent duplicate pending requests
        Optional<FoodRequest> existing = foodRequestRepository.findByDonationAndReceiver(donation, receiver);
        if (existing.isPresent() && existing.get().getStatus() == RequestStatus.PENDING) {
            throw new IllegalArgumentException("You already have an active request for this donation");
        }

        // Compute match score
        long totalReqs = foodRequestRepository.countByReceiver(receiver);
        long acceptedReqs = foodRequestRepository.countByReceiverAndStatus(receiver, RequestStatus.ACCEPTED);
        double reliability = totalReqs > 0 ? (double) acceptedReqs / totalReqs : 0.8;
        MatchScoreDto matchScore = matchingEngine.evaluateMatch(donation, receiver, reliability);

        FoodRequest req = existing.orElseGet(FoodRequest::new);
        req.setDonation(donation);
        req.setReceiver(receiver);
        req.setStatus(RequestStatus.PENDING);
        req.setRequestedServings(dto.getRequestedServings() != null ? dto.getRequestedServings() : donation.getEstimatedServings());
        req.setReceiverNotes(dto.getReceiverNotes());
        req.setMatchScore(matchScore.getTotalScore());
        req.setRequestedAt(Instant.now());
        req.setRespondedAt(null);

        FoodRequest saved = foodRequestRepository.save(req);

        // Update donation status to REQUESTED
        donation.setStatus(DonationStatus.REQUESTED);
        donation.setUpdatedAt(Instant.now());
        donationRepository.save(donation);

        // Notify donor
        notificationService.createNotification(
                donation.getDonor(),
                "New Food Request Received",
                receiver.getOrganizationName() + " requested your donation '" + donation.getTitle() + "'.",
                "REQUEST_SUBMITTED",
                donation.getId()
        );

        return new FoodRequestResponseDto(saved);
    }

    @Transactional
    public FoodRequestResponseDto acceptRequest(Long requestId, User donor) {
        FoodRequest req = foodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        Donation donation = req.getDonation();
        if (!donation.getDonor().getId().equals(donor.getId()) && donor.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("Only the donor can accept this request");
        }

        if (donation.getStatus() != DonationStatus.REQUESTED && donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new InvalidStateTransitionException("Cannot accept request; donation is already " + donation.getStatus());
        }

        req.setStatus(RequestStatus.ACCEPTED);
        req.setRespondedAt(Instant.now());
        FoodRequest savedReq = foodRequestRepository.save(req);

        // Transition donation to ACCEPTED
        donation.setStatus(DonationStatus.ACCEPTED);
        donation.setUpdatedAt(Instant.now());
        donationRepository.save(donation);

        // Reject other pending requests for this donation
        List<FoodRequest> otherRequests = foodRequestRepository.findByDonationAndStatus(donation, RequestStatus.PENDING);
        for (FoodRequest other : otherRequests) {
            if (!other.getId().equals(req.getId())) {
                other.setStatus(RequestStatus.REJECTED);
                other.setRespondedAt(Instant.now());
                foodRequestRepository.save(other);
                notificationService.createNotification(
                        other.getReceiver(),
                        "Request Update",
                        "Another NGO was matched for donation '" + donation.getTitle() + "'.",
                        "REQUEST_REJECTED",
                        donation.getId()
                );
            }
        }

        // Notify accepted NGO
        notificationService.createNotification(
                req.getReceiver(),
                "Request Accepted!",
                "Your request for '" + donation.getTitle() + "' was accepted! A volunteer task is now created for pickup.",
                "REQUEST_ACCEPTED",
                donation.getId()
        );

        return new FoodRequestResponseDto(savedReq);
    }

    @Transactional
    public FoodRequestResponseDto declineRequest(Long requestId, User donor) {
        FoodRequest req = foodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        Donation donation = req.getDonation();
        if (!donation.getDonor().getId().equals(donor.getId()) && donor.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("Only the donor can decline this request");
        }

        req.setStatus(RequestStatus.REJECTED);
        req.setRespondedAt(Instant.now());
        FoodRequest savedReq = foodRequestRepository.save(req);

        // If no more pending requests, revert donation to AVAILABLE
        List<FoodRequest> remainingPending = foodRequestRepository.findByDonationAndStatus(donation, RequestStatus.PENDING);
        if (remainingPending.isEmpty() && donation.getStatus() == DonationStatus.REQUESTED) {
            donation.setStatus(DonationStatus.AVAILABLE);
            donation.setUpdatedAt(Instant.now());
            donationRepository.save(donation);
        }

        notificationService.createNotification(
                req.getReceiver(),
                "Request Declined",
                "Your request for '" + donation.getTitle() + "' was not accepted by the donor.",
                "REQUEST_DECLINED",
                donation.getId()
        );

        return new FoodRequestResponseDto(savedReq);
    }

    public List<FoodRequestResponseDto> getRequestsForDonation(Long donationId, User donor) {
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found"));

        if (!donation.getDonor().getId().equals(donor.getId()) && donor.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("You can only view requests for your own donations");
        }

        return foodRequestRepository.findByDonation(donation).stream()
                .map(FoodRequestResponseDto::new)
                .collect(Collectors.toList());
    }

    public List<FoodRequestResponseDto> getMyRequests(User receiver) {
        return foodRequestRepository.findByReceiverAndHiddenForReceiverFalseOrderByRequestedAtDesc(receiver).stream()
                .map(FoodRequestResponseDto::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public FoodRequestResponseDto markRequestAsSeen(Long requestId, User receiver) {
        FoodRequest req = foodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (!req.getReceiver().getId().equals(receiver.getId())) {
            throw new UnauthorizedActionException("You can only dismiss your own requests");
        }

        boolean isCompleted = (req.getDonation() != null && req.getDonation().getStatus() == DonationStatus.DELIVERED);
        if (!isCompleted) {
            throw new InvalidStateTransitionException("Only completed requests can be marked as seen and dismissed");
        }

        req.setHiddenForReceiver(true);
        req.setSeenAt(Instant.now());
        FoodRequest saved = foodRequestRepository.save(req);
        return new FoodRequestResponseDto(saved);
    }
}
