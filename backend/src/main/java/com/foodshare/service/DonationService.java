package com.foodshare.service;

import com.foodshare.dto.DonationRequestDto;
import com.foodshare.dto.DonationResponseDto;
import com.foodshare.entity.Donation;
import com.foodshare.entity.DonationStatus;
import com.foodshare.entity.Role;
import com.foodshare.entity.User;
import com.foodshare.exception.InvalidStateTransitionException;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.exception.UnauthorizedActionException;
import com.foodshare.matching.HaversineDistanceCalculator;
import com.foodshare.repository.DonationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final HaversineDistanceCalculator distanceCalculator;
    private final NotificationService notificationService;

    public DonationService(DonationRepository donationRepository,
                           HaversineDistanceCalculator distanceCalculator,
                           NotificationService notificationService) {
        this.donationRepository = donationRepository;
        this.distanceCalculator = distanceCalculator;
        this.notificationService = notificationService;
    }

    @Transactional
    public DonationResponseDto createDonation(DonationRequestDto dto, User donor) {
        if (donor.getRole() != Role.ROLE_DONOR && donor.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("Only registered donors can post surplus food");
        }

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setTitle(dto.getTitle().trim());
        donation.setDescription(dto.getDescription());
        donation.setFoodCategory(dto.getFoodCategory());
        donation.setQuantityKg(dto.getQuantityKg());
        donation.setEstimatedServings(dto.getEstimatedServings() != null ? dto.getEstimatedServings() : (int) Math.round(dto.getQuantityKg() / 0.4));
        donation.setIsVegetarian(dto.getIsVegetarian());
        donation.setPackagingType(dto.getPackagingType());
        if (dto.getStorageCondition() != null) {
            donation.setStorageCondition(dto.getStorageCondition());
        }
        donation.setCookedTime(dto.getCookedTime());
        donation.setExpiryTime(dto.getExpiryTime());
        donation.setPickupAddress(dto.getPickupAddress().trim());
        donation.setPickupLatitude(dto.getPickupLatitude());
        donation.setPickupLongitude(dto.getPickupLongitude());
        donation.setStatus(DonationStatus.AVAILABLE);
        donation.setImageUrl(dto.getImageUrl());
        donation.setContactPhone(dto.getContactPhone().trim());

        Donation saved = donationRepository.save(donation);

        notificationService.createNotification(
                donor,
                "Donation Posted",
                "Your donation '" + saved.getTitle() + "' is now live and matching nearby NGOs.",
                "DONATION_CREATED",
                saved.getId()
        );

        return new DonationResponseDto(saved);
    }

    @Transactional
    public DonationResponseDto updateDonation(Long id, DonationRequestDto dto, User user) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with id: " + id));

        if (!donation.getDonor().getId().equals(user.getId()) && user.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("You can only modify your own donations");
        }

        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new InvalidStateTransitionException("Cannot edit donation when status is " + donation.getStatus());
        }

        donation.setTitle(dto.getTitle().trim());
        donation.setDescription(dto.getDescription());
        donation.setFoodCategory(dto.getFoodCategory());
        donation.setQuantityKg(dto.getQuantityKg());
        donation.setEstimatedServings(dto.getEstimatedServings());
        donation.setIsVegetarian(dto.getIsVegetarian());
        donation.setPackagingType(dto.getPackagingType());
        donation.setCookedTime(dto.getCookedTime());
        donation.setExpiryTime(dto.getExpiryTime());
        donation.setPickupAddress(dto.getPickupAddress().trim());
        donation.setPickupLatitude(dto.getPickupLatitude());
        donation.setPickupLongitude(dto.getPickupLongitude());
        if (dto.getImageUrl() != null) donation.setImageUrl(dto.getImageUrl());
        donation.setContactPhone(dto.getContactPhone().trim());
        donation.setUpdatedAt(Instant.now());

        return new DonationResponseDto(donationRepository.save(donation));
    }

    @Transactional
    public DonationResponseDto cancelDonation(Long id, User user) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with id: " + id));

        if (!donation.getDonor().getId().equals(user.getId()) && user.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("You can only cancel your own donations");
        }

        if (donation.getStatus() != DonationStatus.AVAILABLE && donation.getStatus() != DonationStatus.REQUESTED) {
            throw new InvalidStateTransitionException("Cannot cancel donation once it has been accepted or picked up");
        }

        donation.setStatus(DonationStatus.CANCELLED);
        donation.setUpdatedAt(Instant.now());
        Donation saved = donationRepository.save(donation);

        notificationService.createNotification(
                donation.getDonor(),
                "Donation Cancelled",
                "Your donation '" + donation.getTitle() + "' has been cancelled.",
                "DONATION_CANCELLED",
                saved.getId()
        );

        return new DonationResponseDto(saved);
    }

    public DonationResponseDto getDonationById(Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found with id: " + id));
        return new DonationResponseDto(donation);
    }

    public List<DonationResponseDto> getMyDonations(User donor) {
        return donationRepository.findByDonorOrderByCreatedAtDesc(donor).stream()
                .map(DonationResponseDto::new)
                .collect(Collectors.toList());
    }

    public List<DonationResponseDto> searchDonations(
            DonationStatus status,
            String category,
            Boolean isVegetarian,
            Double userLat,
            Double userLng,
            Double radiusKm,
            String query) {

        List<Donation> all = status != null ?
                donationRepository.findByStatusOrderByExpiryTimeAsc(status) :
                donationRepository.findAll();

        return all.stream()
                .filter(d -> {
                    if (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL")) {
                        if (!d.getFoodCategory().equalsIgnoreCase(category)) return false;
                    }
                    if (isVegetarian != null) {
                        if (!d.getIsVegetarian().equals(isVegetarian)) return false;
                    }
                    if (query != null && !query.isBlank()) {
                        String q = query.toLowerCase();
                        boolean matchesTitle = d.getTitle().toLowerCase().contains(q);
                        boolean matchesDesc = d.getDescription() != null && d.getDescription().toLowerCase().contains(q);
                        boolean matchesAddress = d.getPickupAddress().toLowerCase().contains(q);
                        if (!matchesTitle && !matchesDesc && !matchesAddress) return false;
                    }
                    if (userLat != null && userLng != null && radiusKm != null && radiusKm > 0) {
                        if (d.getPickupLatitude() == null || d.getPickupLongitude() == null) return false;
                        double dist = distanceCalculator.calculateDistance(
                                userLat, userLng, d.getPickupLatitude(), d.getPickupLongitude());
                        if (dist > radiusKm) return false;
                    }
                    return true;
                })
                .map(DonationResponseDto::new)
                .sorted((d1, d2) -> {
                    int p = Double.compare(
                            d2.getDynamicPriorityScore() != null ? d2.getDynamicPriorityScore() : 0.0,
                            d1.getDynamicPriorityScore() != null ? d1.getDynamicPriorityScore() : 0.0
                    );
                    if (p != 0) return p;
                    return d1.getExpiryTime().compareTo(d2.getExpiryTime());
                })
                .collect(Collectors.toList());
    }
}