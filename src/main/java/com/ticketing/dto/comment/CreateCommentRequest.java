package com.ticketing.dto.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request object for creating a new comment on a ticket")
public class CreateCommentRequest {
    @Schema(
        description = "The text content of the comment",
        example = "I've checked the logs and found the root cause of the issue.",
        maxLength = 5000
    )
    @NotBlank(message = "Comment text is required")
    @Size(max = 5000, message = "Comment must not exceed 5000 characters")
    private String commentText;
}