package com.ticketing.dto.attachment;

import com.ticketing.dto.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Attachment response")
public class AttachmentResponse {
    
    @Schema(description = "Attachment ID", example = "1")
    private Long id;
    
    @Schema(description = "Original file name", example = "error_screenshot.png")
    private String fileName;
    
    @Schema(description = "File MIME type", example = "image/png")
    private String fileType;
    
    @Schema(description = "File size in bytes", example = "52428")
    private Long fileSize;
    
    @Schema(description = "User who uploaded the file")
    private UserResponse uploadedBy;
    
    @Schema(description = "Upload timestamp", example = "2025-08-15T10:20:00")
    private LocalDateTime uploadedAt;
}
