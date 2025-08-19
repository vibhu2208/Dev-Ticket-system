package com.ticketing.dto.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request to update a comment")
public class UpdateCommentRequest {
    
    @NotBlank(message = "Comment text cannot be blank")
    @Size(min = 1, max = 1000, message = "Comment text must be between 1 and 1000 characters")
    @Schema(description = "Updated comment text", example = "Updated: Error code is 404 when trying to access")
    private String commentText;
}
