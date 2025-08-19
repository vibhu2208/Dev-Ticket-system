package com.ticketing.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@Schema(description = "Statistics and metrics for the dashboard")
public class DashboardStats {
    @Schema(
        description = "Count of user's own tickets by status",
        example = "{\"open\": 5, \"inProgress\": 3, \"resolved\": 10, \"closed\": 20}"
    )
    private Map<String, Long> myTickets;

    @Schema(
        description = "Count of tickets assigned to the user by status (for support agents)",
        example = "{\"open\": 8, \"inProgress\": 4, \"resolved\": 15}"
    )
    private Map<String, Long> assignedTickets;

    @Schema(
        description = "Total count of tickets by status (for admins)",
        example = "{\"open\": 25, \"inProgress\": 15, \"resolved\": 45, \"closed\": 100}"
    )
    private Map<String, Long> totalTickets;

    @Schema(
        description = "User statistics by role and status (for admins)",
        example = "{\"active\": 50, \"inactive\": 5, \"byRole\": {\"user\": 30, \"supportAgent\": 15, \"admin\": 5}}"
    )
    private Map<String, Object> totalUsers;

    @Schema(
        description = "Number of tickets not assigned to any support agent",
        example = "12"
    )
    private Long unassignedTickets;

    @Schema(
        description = "Average time taken to resolve tickets (in hours)",
        example = "48.5"
    )
    private Double averageResolutionTime;

    @Schema(
        description = "Count of tickets by priority level",
        example = "{\"low\": 20, \"medium\": 35, \"high\": 15, \"urgent\": 5}"
    )
    private Map<String, Long> ticketsByPriority;
}