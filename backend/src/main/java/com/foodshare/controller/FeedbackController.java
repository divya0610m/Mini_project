package com.foodshare.controller;

import com.foodshare.dto.FeedbackDto;
import com.foodshare.dto.FeedbackResponseDto;
import com.foodshare.entity.User;
import com.foodshare.service.AuthService;
import com.foodshare.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@Tag(name = "Feedback & Ratings", description = "Endpoints for star ratings and reviews post-delivery")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final AuthService authService;

    public FeedbackController(FeedbackService feedbackService, AuthService authService) {
        this.feedbackService = feedbackService;
        this.authService = authService;
    }

    @PostMapping
    @Operation(summary = "Submit a rating (1-5) and feedback comment for a delivered donation")
    public ResponseEntity<FeedbackResponseDto> submitFeedback(
            @Valid @RequestBody FeedbackDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User fromUser = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(feedbackService.submitFeedback(dto, fromUser));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all reviews and ratings for a user")
    public ResponseEntity<List<FeedbackResponseDto>> getFeedbackForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(feedbackService.getFeedbackForUser(userId));
    }

    @GetMapping("/user/{userId}/average")
    @Operation(summary = "Get average star rating for a user")
    public ResponseEntity<Map<String, Object>> getAverageRating(@PathVariable Long userId) {
        Double avg = feedbackService.getAverageRating(userId);
        return ResponseEntity.ok(Map.of("userId", userId, "averageRating", avg));
    }
}
