package com.ticketing.controller;

import com.ticketing.dto.comment.CommentResponse;
import com.ticketing.dto.comment.CreateCommentRequest;
import com.ticketing.dto.comment.UpdateCommentRequest;
import com.ticketing.dto.common.ApiResponse;
import com.ticketing.model.User;
import com.ticketing.service.AuthService;
import com.ticketing.service.CommentService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Ticket comments management APIs")
@SecurityRequirement(name = "bearerAuth")
public class CommentController {

    private final CommentService commentService;
    private final AuthService authService;
    private final TicketService ticketService;

    @Operation(
        summary = "Get ticket comments",
        description = "Retrieve all comments for a specific ticket. User must have access to the ticket."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved comments",
            content = @Content(schema = @Schema(implementation = CommentResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - No permission to view this ticket's comments",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket not found",
            content = @Content
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getTicketComments(
            @Parameter(description = "ID of the ticket to get comments for", required = true)
            @PathVariable Long ticketId) {
        User currentUser = authService.getCurrentUser();
        
        // Verify user can access the ticket
        if (!ticketService.canUserAccessTicket(ticketId, currentUser)) {
            throw new IllegalArgumentException("Access denied: You don't have permission to view this ticket's comments");
        }

        List<CommentResponse> comments = commentService.getTicketComments(ticketId);
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @Operation(
        summary = "Add comment to ticket",
        description = "Add a new comment to a specific ticket. User must have access to the ticket."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Comment added successfully",
            content = @Content(schema = @Schema(implementation = CommentResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid request body",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - No permission to comment on this ticket",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket not found",
            content = @Content
        )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @Parameter(description = "ID of the ticket to add comment to", required = true)
            @PathVariable Long ticketId,
            @Parameter(description = "Comment details", required = true)
            @Valid @RequestBody CreateCommentRequest request) {
        User currentUser = authService.getCurrentUser();
        
        // Verify user can access the ticket
        if (!ticketService.canUserAccessTicket(ticketId, currentUser)) {
            throw new IllegalArgumentException("Access denied: You don't have permission to add comments to this ticket");
        }

        CommentResponse comment = commentService.addComment(ticketId, request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Comment added successfully", comment));
    }

    @Operation(
        summary = "Update a comment",
        description = "Update an existing comment on a ticket. Only comment author or admin can update."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Comment updated successfully",
            content = @Content(schema = @Schema(implementation = CommentResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid request body",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - Can only update own comments",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Comment or ticket not found",
            content = @Content
        )
    })
    @PutMapping("/{commentId}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @Parameter(description = "ID of the ticket", required = true)
            @PathVariable Long ticketId,
            @Parameter(description = "ID of the comment to update", required = true)
            @PathVariable Long commentId,
            @Parameter(description = "Updated comment details", required = true)
            @Valid @RequestBody UpdateCommentRequest request,
            @CurrentUser User currentUser) {
        
        CommentResponse response = commentService.updateComment(ticketId, commentId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Comment updated successfully", response));
    }

    @Operation(
        summary = "Delete a comment",
        description = "Delete a comment from a ticket. Only comment author or admin can delete."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Comment deleted successfully",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - Can only delete own comments",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Comment or ticket not found",
            content = @Content
        )
    })
    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteComment(
            @Parameter(description = "ID of the ticket", required = true)
            @PathVariable Long ticketId,
            @Parameter(description = "ID of the comment to delete", required = true)
            @PathVariable Long commentId,
            @CurrentUser User currentUser) {
        
        commentService.deleteComment(ticketId, commentId, currentUser);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Comment deleted successfully");
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}