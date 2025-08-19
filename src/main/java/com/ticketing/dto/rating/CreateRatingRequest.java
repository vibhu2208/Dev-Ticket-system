package com.ticketing.dto.rating;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request object for creating or updating a ticket rating")
public class CreateRatingRequest {
    @Schema(
        description = "Rating score from 1 to 5 stars",
        example = "5",
        minimum = "1",
        maximum = "5",
        required = true
    )
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;
    
    @Schema(
        description = "Optional feedback about the ticket resolution",
        example = "Great support! Issue was resolved quickly and effectively.",
        maxLength = 1000
    )
    @Size(max = 1000, message = "Feedback must not exceed 1000 characters")
    private String feedback;
}