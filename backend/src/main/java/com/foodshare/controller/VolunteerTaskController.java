package com.foodshare.controller;

import com.foodshare.dto.TaskStatusUpdateDto;
import com.foodshare.dto.VolunteerTaskDto;
import com.foodshare.entity.User;
import com.foodshare.service.AuthService;
import com.foodshare.service.VolunteerTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Volunteer Delivery Tasks", description = "Endpoints for volunteers to claim tasks, confirm pickup, and verify delivery")
public class VolunteerTaskController {

    private final VolunteerTaskService volunteerTaskService;
    private final AuthService authService;

    public VolunteerTaskController(VolunteerTaskService volunteerTaskService, AuthService authService) {
        this.volunteerTaskService = volunteerTaskService;
        this.authService = authService;
    }

    @GetMapping("/available")
    @Operation(summary = "Get all accepted donations waiting for volunteer pickup")
    public ResponseEntity<List<VolunteerTaskDto>> getAvailableTasks() {
        return ResponseEntity.ok(volunteerTaskService.getAvailableTasks());
    }

    @GetMapping("/my")
    @Operation(summary = "Get tasks assigned to the current volunteer")
    public ResponseEntity<List<VolunteerTaskDto>> getMyTasks(@AuthenticationPrincipal UserDetails userDetails) {
        User volunteer = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(volunteerTaskService.getMyTasks(volunteer));
    }

    @PostMapping("/claim/{donationId}")
    @Operation(summary = "Claim a pickup and delivery task (Volunteer only)")
    public ResponseEntity<VolunteerTaskDto> claimTask(
            @PathVariable Long donationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User volunteer = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(volunteerTaskService.claimTask(donationId, volunteer));
    }

    @PostMapping("/assign")
    @Operation(summary = "Directly assign a volunteer to an accepted donation (Donor or Admin)")
    public ResponseEntity<VolunteerTaskDto> assignVolunteer(
            @RequestParam Long donationId,
            @RequestParam Long volunteerId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User caller = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(volunteerTaskService.assignVolunteer(donationId, volunteerId, caller));
    }

    @PostMapping("/{id}/pickup")
    @Operation(summary = "Confirm food picked up from donor")
    public ResponseEntity<VolunteerTaskDto> markPickedUp(
            @PathVariable Long id,
            @RequestBody(required = false) TaskStatusUpdateDto update,
            @AuthenticationPrincipal UserDetails userDetails) {
        User volunteer = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(volunteerTaskService.markPickedUp(id, update, volunteer));
    }

    @PostMapping("/{id}/deliver")
    @Operation(summary = "Confirm food delivered to NGO receiver with optional proof photo and notes")
    public ResponseEntity<VolunteerTaskDto> markDelivered(
            @PathVariable Long id,
            @RequestBody(required = false) TaskStatusUpdateDto update,
            @AuthenticationPrincipal UserDetails userDetails) {
        User volunteer = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(volunteerTaskService.markDelivered(id, update, volunteer));
    }
}
