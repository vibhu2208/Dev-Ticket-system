package com.ticketing.controller;

import com.ticketing.dto.common.ApiResponse;
import com.ticketing.dto.dashboard.DashboardStats;
import com.ticketing.model.User;
import com.ticketing.service.AuthService;
import com.ticketing.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard statistics and metrics APIs")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuthService authService;

    @Operation(
        summary = "Get dashboard statistics",
        description = """
            Retrieve dashboard statistics based on user role:
            - Users: See statistics for their own tickets
            - Support Agents: See statistics for assigned tickets and their own tickets
            - Admins: See system-wide statistics including user counts and ticket metrics
            """
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved dashboard statistics",
            content = @Content(schema = @Schema(implementation = DashboardStats.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Not authorized to access dashboard",
            content = @Content
        )
    })
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboardStats() {
        User currentUser = authService.getCurrentUser();
        DashboardStats stats = dashboardService.getDashboardStats(currentUser);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}