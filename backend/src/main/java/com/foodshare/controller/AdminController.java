package com.foodshare.controller;

import com.foodshare.dto.AdminAnalyticsDto;
import com.foodshare.dto.UserManagementDto;
import com.foodshare.entity.Role;
import com.foodshare.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Operations & Oversight", description = "Endpoints for platform administrators to manage users, verify NGOs, and monitor metrics")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get platform-wide aggregated metrics, food diverted, and user counts")
    public ResponseEntity<AdminAnalyticsDto> getAnalytics() {
        return ResponseEntity.ok(adminService.getAnalytics());
    }

    @GetMapping("/users")
    @Operation(summary = "List all registered users with optional role filtering")
    public ResponseEntity<List<UserManagementDto>> getUsers(@RequestParam(required = false) Role role) {
        return ResponseEntity.ok(adminService.getAllUsers(role));
    }

    @PostMapping("/users/{id}/verify")
    @Operation(summary = "Approve or revoke NGO verification")
    public ResponseEntity<UserManagementDto> verifyNgo(
            @PathVariable Long id,
            @RequestParam boolean approve) {
        return ResponseEntity.ok(adminService.verifyUser(id, approve));
    }
}
