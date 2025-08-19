package com.ticketing.controller;

import com.ticketing.dto.common.ApiResponse;
import com.ticketing.dto.ticket.*;
import com.ticketing.model.Priority;
import com.ticketing.model.Role;
import com.ticketing.model.TicketStatus;
import com.ticketing.model.User;
import lombok.extern.slf4j.Slf4j;
import com.ticketing.service.AuthService;
import com.ticketing.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Ticket management APIs")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;
    private final AuthService authService;
    private static final Logger log = LoggerFactory.getLogger(TicketController.class);

    @Operation(
        summary = "Get current user's tickets",
        description = "Retrieve all tickets created by the current user with optional status and priority filters"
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
    @GetMapping("/my")
    public ResponseEntity<Page<TicketResponse>> getMyTickets(
            @Parameter(description = "Filter by ticket status (OPEN, IN_PROGRESS, RESOLVED, CLOSED)") 
            @RequestParam(required = false) String status,
            @Parameter(description = "Filter by ticket priority (LOW, MEDIUM, HIGH, URGENT)") 
            @RequestParam(required = false) String priority,
            @Parameter(description = "Pagination parameters") 
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @CurrentUser User currentUser
    ) {
        log.debug("Fetching tickets for user: {}", currentUser.getUsername());
        log.debug("Parameters - status: {}, priority: {}", status, priority);
        
        TicketStatus ticketStatus = null;
        Priority ticketPriority = null;
        
        try {
            ticketStatus = status != null ? TicketStatus.valueOf(status.toUpperCase()) : null;
            ticketPriority = priority != null ? Priority.valueOf(priority.toUpperCase()) : null;
            log.debug("Converted - ticketStatus: {}, ticketPriority: {}", ticketStatus, ticketPriority);
        } catch (IllegalArgumentException e) {
            log.error("Invalid enum value - status: {}, priority: {}", status, priority, e);
            throw new IllegalArgumentException("Invalid status or priority value", e);
        }

        return ResponseEntity.ok(ticketService.getUserTickets(currentUser, ticketStatus, ticketPriority, pageable));
    }

    @Operation(
        summary = "Get assigned tickets",
        description = "Retrieve all tickets assigned to the current support agent or admin"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved assigned tickets",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Not authorized - Requires SUPPORT_AGENT or ADMIN role",
            content = @Content
        )
    })
    @GetMapping("/assigned")
    @PreAuthorize("hasRole('SUPPORT_AGENT') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getAssignedTickets(
            @Parameter(description = "Filter by ticket status") 
            @RequestParam(required = false) TicketStatus status,
            @Parameter(description = "Filter by ticket priority") 
            @RequestParam(required = false) Priority priority,
            @Parameter(description = "Pagination parameters") 
            @PageableDefault(size = 10) Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        Page<TicketResponse> tickets = ticketService.getAssignedTickets(currentUser, status, priority, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getAllTickets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long user,
            @RequestParam(required = false) Long agent,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<TicketResponse> tickets = ticketService.getAllTickets(search, status, priority, user, agent, pageable);
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TicketResponse>> createTicket(@Valid @RequestBody CreateTicketRequest request) {
        User currentUser = authService.getCurrentUser();
        TicketResponse ticket = ticketService.createTicket(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Ticket created successfully", ticket));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketById(@PathVariable Long id) {
        User currentUser = authService.getCurrentUser();
        TicketResponse ticket = ticketService.getTicketById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(ticket));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketResponse>> updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketRequest request) {
        User currentUser = authService.getCurrentUser();
        TicketResponse ticket = ticketService.updateTicket(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket updated successfully", ticket));
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('SUPPORT_AGENT') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TicketResponse>> assignTicket(
            @PathVariable Long id,
            @Valid @RequestBody AssignTicketRequest request) {
        User currentUser = authService.getCurrentUser();
        TicketResponse ticket = ticketService.assignTicket(id, request.getAssignedToId(), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket assigned successfully", ticket));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TicketResponse>> changeTicketStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request) {
        User currentUser = authService.getCurrentUser();
        TicketResponse ticket = ticketService.changeStatus(id, request.getStatus(), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket status updated successfully", ticket));
    }

    @PutMapping("/{id}/force-assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TicketResponse>> forceAssignTicket(
            @PathVariable Long id,
            @Valid @RequestBody AssignTicketRequest request) {
        User currentUser = authService.getCurrentUser();
        TicketResponse ticket = ticketService.assignTicket(id, request.getAssignedToId(), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket force assigned successfully", ticket));
    }

    @PutMapping("/{id}/force-close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TicketResponse>> forceCloseTicket(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request) {
        User currentUser = authService.getCurrentUser();
        
        if (request.getStatus() != TicketStatus.RESOLVED && request.getStatus() != TicketStatus.CLOSED) {
            throw new IllegalArgumentException("Can only force resolve or close tickets");
        }
        
        TicketResponse ticket = ticketService.changeStatus(id, request.getStatus(), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket status force updated successfully", ticket));
    }

    @Operation(
        summary = "Delete a ticket",
        description = "Delete a ticket (Admin only)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Ticket deleted successfully",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - Admin only",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket not found",
            content = @Content
        )
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteTicket(
            @Parameter(description = "Ticket ID") @PathVariable Long id,
            @CurrentUser User currentUser) {
        
        ticketService.deleteTicket(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket deleted successfully"));
    }
}