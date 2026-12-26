package com.foodshare.controller;

import com.foodshare.dto.FoodRequestDto;
import com.foodshare.dto.FoodRequestResponseDto;
import com.foodshare.entity.User;
import com.foodshare.service.AuthService;
import com.foodshare.service.FoodRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@Tag(name = "Food Requests & Matching Workflow", description = "Endpoints for NGO surplus requests and donor accept/decline actions")
public class FoodRequestController {

    private final FoodRequestService foodRequestService;
    private final AuthService authService;

    public FoodRequestController(FoodRequestService foodRequestService, AuthService authService) {
        this.foodRequestService = foodRequestService;
        this.authService = authService;
    }

    @PostMapping
    @Operation(summary = "Submit a request to claim a surplus donation (NGO Receiver only)")
    public ResponseEntity<FoodRequestResponseDto> submitRequest(
            @Valid @RequestBody FoodRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User receiver = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(foodRequestService.submitRequest(dto, receiver));
    }

    @PostMapping("/{id}/accept")
    @Operation(summary = "Accept an NGO food request (Donor only)")
    public ResponseEntity<FoodRequestResponseDto> acceptRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User donor = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(foodRequestService.acceptRequest(id, donor));
    }

    @PostMapping("/{id}/decline")
    @Operation(summary = "Decline an NGO food request (Donor only)")
    public ResponseEntity<FoodRequestResponseDto> declineRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User donor = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(foodRequestService.declineRequest(id, donor));
    }

    @GetMapping("/my")
    @Operation(summary = "Get all requests submitted by the current NGO")
    public ResponseEntity<List<FoodRequestResponseDto>> getMyRequests(@AuthenticationPrincipal UserDetails userDetails) {
        User receiver = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(foodRequestService.getMyRequests(receiver));
    }

    @PatchMapping("/{id}/seen")
    @Operation(summary = "Mark a completed request as seen and dismiss it from active view (NGO Receiver only)")
    public ResponseEntity<FoodRequestResponseDto> markRequestAsSeen(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User receiver = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(foodRequestService.markRequestAsSeen(id, receiver));
    }

    @GetMapping("/donation/{donationId}")
    @Operation(summary = "Get all requests submitted for a specific donation (Donor only)")
    public ResponseEntity<List<FoodRequestResponseDto>> getRequestsForDonation(
            @PathVariable Long donationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User donor = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(foodRequestService.getRequestsForDonation(donationId, donor));
    }
}
