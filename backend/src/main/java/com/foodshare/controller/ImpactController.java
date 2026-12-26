package com.foodshare.controller;

import com.foodshare.dto.ImpactReportDto;
import com.foodshare.entity.User;
import com.foodshare.service.AuthService;
import com.foodshare.service.ImpactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/impact")
@Tag(name = "Impact & Carbon Analytics", description = "Public & personalized impact reports showing kg of food diverted, meals served, and CO2 emissions saved")
public class ImpactController {

    private final ImpactService impactService;
    private final AuthService authService;

    public ImpactController(ImpactService impactService, AuthService authService) {
        this.impactService = impactService;
        this.authService = authService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get platform-wide total impact statistics (public)")
    public ResponseEntity<ImpactReportDto> getGlobalSummary() {
        return ResponseEntity.ok(impactService.getGlobalImpact());
    }

    @GetMapping("/my")
    @Operation(summary = "Get personal impact report for the authenticated user")
    public ResponseEntity<ImpactReportDto> getMyImpact(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(impactService.getDonorImpact(user));
    }
}
