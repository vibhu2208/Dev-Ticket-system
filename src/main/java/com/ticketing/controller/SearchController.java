package com.ticketing.controller;

import com.ticketing.dto.common.ApiResponse;
import com.ticketing.dto.ticket.TicketResponse;
import com.ticketing.dto.user.UserResponse;
import com.ticketing.model.Priority;
import com.ticketing.model.Role;
import com.ticketing.model.TicketStatus;
import com.ticketing.model.User;
import com.ticketing.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Search APIs for tickets and users")
@SecurityRequirement(name = "bearerAuth")
public class SearchController {

    private final SearchService searchService;

    @Operation(
        summary = "Search tickets",
        description = """
            Search and filter tickets based on multiple criteria:
            - Text search across subject and description
            - Filter by status, priority
            - Filter by ticket creator (user) or assigned agent
            Access level based on role:
            - Users: Can only search their own tickets
            - Support Agents: Can search assigned tickets
            - Admins: Can search all tickets
            """
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved tickets",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        )
    })
    @GetMapping("/tickets")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> searchTickets(
            @Parameter(description = "Search term for ticket subject and description")
            @RequestParam(required = false) String q,
            @Parameter(description = "Filter by ticket status")
            @RequestParam(required = false) TicketStatus status,
            @Parameter(description = "Filter by ticket priority")
            @RequestParam(required = false) Priority priority,
            @Parameter(description = "Filter by ticket creator ID")
            @RequestParam(required = false) Long user,
            @Parameter(description = "Filter by assigned agent ID")
            @RequestParam(required = false) Long agent,
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 10) Pageable pageable,
            @CurrentUser User currentUser) {
        
        Page<TicketResponse> tickets = searchService.searchTickets(q, status, priority, user, agent, currentUser, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @Operation(
        summary = "Search users",
        description = """
            Search and filter users based on multiple criteria:
            - Text search across username and full name
            - Filter by role
            - Filter by active status
            Admin access only.
            """
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved users",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Not authorized - Requires ADMIN role",
            content = @Content
        )
    })
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> searchUsers(
            @Parameter(description = "Search term for username and full name")
            @RequestParam(required = false) String q,
            @Parameter(description = "Filter by user role")
            @RequestParam(required = false) Role role,
            @Parameter(description = "Filter by user active status")
            @RequestParam(required = false) Boolean active,
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 10) Pageable pageable) {
        
        Page<UserResponse> users = searchService.searchUsers(q, role, active, pageable);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/my-tickets")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> searchMyTickets(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Priority priority,
            @PageableDefault(size = 10) Pageable pageable,
            @CurrentUser User currentUser) {
        
        Page<TicketResponse> tickets = searchService.searchUserTickets(currentUser, q, status, priority, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @GetMapping("/assigned-tickets")
    @PreAuthorize("hasRole('SUPPORT_AGENT') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> searchAssignedTickets(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Priority priority,
            @PageableDefault(size = 10) Pageable pageable,
            @CurrentUser User currentUser) {
        
        Page<TicketResponse> tickets = searchService.searchAssignedTickets(currentUser, q, status, priority, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }
}