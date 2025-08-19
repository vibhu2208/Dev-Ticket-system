package com.ticketing.dto.comment;

import com.ticketing.dto.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@Schema(description = "Response object containing comment details")
public class CommentResponse {
    @Schema(description = "Unique identifier of the comment", example = "1")
    private Long id;

    @Schema(description = "The text content of the comment", example = "Issue has been investigated and root cause identified.")
    private String commentText;

    @Schema(description = "User who created the comment")
    private UserResponse user;

    @Schema(description = "Timestamp when the comment was created", example = "2025-08-15T10:30:00Z")
    private LocalDateTime createdAt;
}