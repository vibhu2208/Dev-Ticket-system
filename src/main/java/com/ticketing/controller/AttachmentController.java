package com.ticketing.controller;

import com.ticketing.dto.attachment.AttachmentResponse;
import com.ticketing.dto.common.ApiResponse;
import com.ticketing.model.User;
import com.ticketing.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
@Tag(name = "Attachments", description = "Ticket attachments management APIs")
@SecurityRequirement(name = "bearerAuth")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @Operation(
        summary = "List ticket attachments",
        description = "Retrieve all attachments for a specific ticket with pagination"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved attachments",
            content = @Content(schema = @Schema(implementation = Page.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket not found",
            content = @Content
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<Page<AttachmentResponse>>> getTicketAttachments(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @PageableDefault(size = 10) Pageable pageable,
            @CurrentUser User currentUser) {
        
        Page<AttachmentResponse> attachments = attachmentService.getTicketAttachments(ticketId, currentUser, pageable);
        return ResponseEntity.ok(ApiResponse.success(attachments));
    }

    @Operation(
        summary = "Upload attachment",
        description = "Upload a file attachment to a ticket"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "File uploaded successfully",
            content = @Content(schema = @Schema(implementation = AttachmentResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid file or file too large",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Ticket not found",
            content = @Content
        )
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<AttachmentResponse>> uploadAttachment(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @Parameter(description = "File to upload") @RequestParam("file") MultipartFile file,
            @CurrentUser User currentUser) {
        
        AttachmentResponse response = attachmentService.uploadAttachment(ticketId, file, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("File uploaded successfully", response));
    }

    @Operation(
        summary = "Download attachment",
        description = "Download a specific attachment file"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "File downloaded successfully",
            content = @Content(mediaType = "application/octet-stream")
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Attachment or ticket not found",
            content = @Content
        )
    })
    @GetMapping("/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @Parameter(description = "Attachment ID") @PathVariable Long attachmentId,
            @CurrentUser User currentUser) {
        
        Resource resource = attachmentService.downloadAttachment(ticketId, attachmentId, currentUser);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"" + resource.getFilename() + "\"")
            .body(resource);
    }

    @Operation(
        summary = "Delete attachment",
        description = "Delete a specific attachment from a ticket"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Attachment deleted successfully",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Not authenticated",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied",
            content = @Content
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Attachment or ticket not found",
            content = @Content
        )
    })
    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteAttachment(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @Parameter(description = "Attachment ID") @PathVariable Long attachmentId,
            @CurrentUser User currentUser) {
        
        attachmentService.deleteAttachment(ticketId, attachmentId, currentUser);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Attachment deleted successfully");
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
