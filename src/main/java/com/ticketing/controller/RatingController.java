package com.ticketing.controller;

import com.ticketing.dto.common.ApiResponse;
import com.ticketing.dto.rating.CreateRatingRequest;
import com.ticketing.dto.rating.RatingResponse;
import com.ticketing.model.User;
import com.ticketing.service.AuthService;
import com.ticketing.service.TicketRatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets/{ticketId}/rating")
@RequiredArgsConstructor
@Tag(name = "Ratings", description = "Ticket rating management APIs")
@SecurityRequirement(name = "bearerAuth")
public class RatingController {

    private final TicketRatingService ratingService;
    private final AuthService authService;

    @Operation(
        summary = "Create ticket rating",
        description = "Rate a resolved ticket with a score (1-5) and optional feedback. Only the ticket creator can rate."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Rating created successfully",
            content = @Content(schema = @Schema(implementation = RatingResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid rating details or ticket not in resolved state",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Not authorized - Only ticket creator can rate",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket not found",
            content = @Content
        )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<RatingResponse>> createRating(
            @Parameter(description = "ID of the ticket to rate", required = true)
            @PathVariable Long ticketId,
            @Parameter(description = "Rating details", required = true)
            @Valid @RequestBody CreateRatingRequest request) {
        User currentUser = authService.getCurrentUser();
        RatingResponse rating = ratingService.createRating(ticketId, request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Rating created successfully", rating));
    }

    @Operation(
        summary = "Get ticket rating",
        description = "Retrieve the rating for a specific ticket."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Rating retrieved successfully",
            content = @Content(schema = @Schema(implementation = RatingResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Not authorized to view this rating",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket or rating not found",
            content = @Content
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<RatingResponse>> getRating(
            @Parameter(description = "ID of the ticket to get rating for", required = true)
            @PathVariable Long ticketId) {
        User currentUser = authService.getCurrentUser();
        RatingResponse rating = ratingService.getRating(ticketId, currentUser);
        return ResponseEntity.ok(ApiResponse.success(rating));
    }

    @Operation(
        summary = "Update ticket rating",
        description = "Update an existing rating for a ticket. Only the ticket creator can update the rating."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Rating updated successfully",
            content = @Content(schema = @Schema(implementation = RatingResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid rating details",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Not authorized - Only ticket creator can update rating",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket or rating not found",
            content = @Content
        )
    })
    @PutMapping
    public ResponseEntity<ApiResponse<RatingResponse>> updateRating(
            @Parameter(description = "ID of the ticket to update rating for", required = true)
            @PathVariable Long ticketId,
            @Parameter(description = "Updated rating details", required = true)
            @Valid @RequestBody CreateRatingRequest request) {
        User currentUser = authService.getCurrentUser();
        RatingResponse rating = ratingService.updateRating(ticketId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Rating updated successfully", rating));
    }
}