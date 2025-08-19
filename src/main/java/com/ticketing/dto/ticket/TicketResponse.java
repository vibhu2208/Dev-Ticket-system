package com.ticketing.dto.ticket;

import com.ticketing.dto.comment.CommentResponse;
import com.ticketing.dto.user.UserResponse;
import com.ticketing.model.Priority;
import com.ticketing.model.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@Schema(description = "Response object containing ticket details")
public class TicketResponse {
    @Schema(description = "Unique identifier of the ticket", example = "1")
    private Long id;
    
    @Schema(description = "Subject of the ticket", example = "Login Issue")
    private String subject;
    
    @Schema(description = "Detailed description of the ticket", example = "Unable to login to the application")
    private String description;
    
    @Schema(description = "Priority level of the ticket", example = "HIGH")
    private Priority priority;
    
    @Schema(description = "Current status of the ticket", example = "OPEN")
    private TicketStatus status;
    
    @Schema(description = "User who created the ticket")
    private UserResponse createdBy;
    
    @Schema(description = "Support agent assigned to the ticket")
    private UserResponse assignedTo;
    
    @Schema(description = "Timestamp when the ticket was created", example = "2025-08-15T10:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Timestamp when the ticket was last updated", example = "2025-08-15T11:30:00")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Timestamp when the ticket was resolved", example = "2025-08-15T14:20:00")
    private LocalDateTime resolvedAt;
    
    @Schema(description = "Timestamp when the ticket was closed", example = "2025-08-15T15:00:00")
    private LocalDateTime closedAt;
    
    @Schema(description = "List of comments on the ticket")
    private List<CommentResponse> comments;
    
    @Schema(description = "Total number of comments on the ticket", example = "5")
    private Integer commentsCount;
    
    @Schema(description = "Total number of attachments on the ticket", example = "2")
    private Integer attachmentsCount;
}