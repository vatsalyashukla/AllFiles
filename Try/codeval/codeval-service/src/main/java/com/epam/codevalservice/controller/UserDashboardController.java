package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.DashboardResponseDto;
import com.epam.codevalservice.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "User-facing dashboard operations")
@SecurityRequirement(name = "bearerAuth")
public class UserDashboardController {

    private final DashboardService dashboardService;

    public UserDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Get user dashboard", description = "Returns the authenticated user's assigned assessment summaries with attempt history "
            + "and action-state signals (canStart, canResume, canReview). "
            + "Requires a valid Bearer JWT token. Returns 401 if the token is missing or invalid.")
    @ApiResponse(responseCode = "200", description = "Dashboard retrieved successfully")
    @ApiResponse(responseCode = "401", description = "Missing or invalid Bearer token")
    @ApiResponse(responseCode = "500", description = "Unexpected server error")
    public ResponseEntity<DashboardResponseDto> getDashboard(
            @Parameter(hidden = true) Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            return ResponseEntity.ok(dashboardService.getDashboardForUser(authentication.getName()));
        } catch (UsernameNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
