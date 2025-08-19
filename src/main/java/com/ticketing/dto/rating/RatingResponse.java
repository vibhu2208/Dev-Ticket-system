package com.ticketing.dto.rating;

import com.ticketing.dto.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@Schema(description = "Response object containing ticket rating details")
public class RatingResponse {
    @Schema(description = "Unique identifier of the rating", example = "1")
    private Long id;

    @Schema(description = "Rating score from 1 to 5 stars", example = "5")
    private Integer rating;

    @Schema(description = "Optional feedback about the ticket resolution", 
           example = "Great support! Issue was resolved quickly and effectively.")
    private String feedback;

    @Schema(description = "User who created the rating")
    private UserResponse createdBy;

    @Schema(description = "Timestamp when the rating was created", 
           example = "2025-08-15T10:30:00Z")
    private LocalDateTime createdAt;
}