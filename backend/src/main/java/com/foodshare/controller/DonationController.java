package com.foodshare.controller;

import com.foodshare.dto.DonationRequestDto;
import com.foodshare.dto.DonationResponseDto;
import com.foodshare.dto.MatchScoreDto;
import com.foodshare.dto.UserProfileDto;
import com.foodshare.entity.DonationStatus;
import com.foodshare.entity.User;
import com.foodshare.service.AuthService;
import com.foodshare.service.DonationService;
import com.foodshare.service.MatchingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
@Tag(name = "Surplus Food Donations", description = "Endpoints for creating, managing, and browsing surplus food posts")
public class DonationController {

    private final DonationService donationService;
    private final AuthService authService;
    private final MatchingService matchingService;

    public DonationController(DonationService donationService,
                              AuthService authService,
                              MatchingService matchingService) {
        this.donationService = donationService;
        this.authService = authService;
        this.matchingService = matchingService;
    }

    @PostMapping
    @Operation(summary = "Create a new surplus food donation (Donors only)")
    public ResponseEntity<DonationResponseDto> createDonation(
            @Valid @RequestBody DonationRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User donor = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(donationService.createDonation(dto, donor));
    }

    @GetMapping
    @Operation(summary = "Search & filter donations by category, status, vegetarian, radius, and query")
    public ResponseEntity<List<DonationResponseDto>> searchDonations(
            @RequestParam(required = false) DonationStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isVegetarian,
            @RequestParam(required = false) Double userLat,
            @RequestParam(required = false) Double userLng,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(donationService.searchDonations(status, category, isVegetarian, userLat, userLng, radiusKm, query));
    }

    @GetMapping("/my")
    @Operation(summary = "Get donations created by the authenticated donor")
    public ResponseEntity<List<DonationResponseDto>> getMyDonations(@AuthenticationPrincipal UserDetails userDetails) {
        User donor = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(donationService.getMyDonations(donor));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get donation details by ID")
    public ResponseEntity<DonationResponseDto> getDonationById(@PathVariable Long id) {
        return ResponseEntity.ok(donationService.getDonationById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing surplus food donation (Donor only, before acceptance)")
    public ResponseEntity<DonationResponseDto> updateDonation(
            @PathVariable Long id,
            @Valid @RequestBody DonationRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(donationService.updateDonation(id, dto, user));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a surplus food donation")
    public ResponseEntity<DonationResponseDto> cancelDonation(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(donationService.cancelDonation(id, user));
    }

    @GetMapping("/{id}/matches")
    @Operation(summary = "Intelligent Matching: Get ranked candidate receivers with score breakdown")
    public ResponseEntity<List<MatchScoreDto>> getMatches(@PathVariable Long id) {
        return ResponseEntity.ok(matchingService.findBestReceiversForDonation(id));
    }

    @GetMapping("/{id}/suggest-volunteer")
    @Operation(summary = "Auto-suggest nearest available volunteer for this donation pickup")
    public ResponseEntity<UserProfileDto> suggestVolunteer(@PathVariable Long id) {
        return ResponseEntity.ok(matchingService.suggestNearestVolunteer(id));
    }
}
