package com.ticketing.service;

import com.ticketing.dto.attachment.AttachmentResponse;
import com.ticketing.dto.user.UserResponse;
import com.ticketing.exception.ResourceNotFoundException;
import com.ticketing.model.Attachment;
import com.ticketing.model.Role;
import com.ticketing.model.Ticket;
import com.ticketing.model.User;
import com.ticketing.repository.AttachmentRepository;
import com.ticketing.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TicketRepository ticketRepository;
    private final TicketService ticketService;

    @Value("${app.file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${app.file.max-size:10485760}") // 10MB default
    private long maxFileSize;

    @Transactional(readOnly = true)
    public Page<AttachmentResponse> getTicketAttachments(Long ticketId, User user, Pageable pageable) {
        // Validate user can access ticket
        if (!ticketService.canUserAccessTicket(ticketId, user)) {
            throw new IllegalArgumentException("Access denied: You don't have permission to view this ticket's attachments");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        List<Attachment> attachments = attachmentRepository.findByTicketOrderByCreatedAtAsc(ticket);
        List<AttachmentResponse> attachmentResponses = attachments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), attachmentResponses.size());
        List<AttachmentResponse> pageContent = attachmentResponses.subList(start, end);

        return new PageImpl<>(pageContent, pageable, attachmentResponses.size());
    }

    public AttachmentResponse uploadAttachment(Long ticketId, MultipartFile file, User user) {
        log.info("Starting file upload for ticket {} by user {}", ticketId, user.getUsername());
        
        try {
            // Validate user can access ticket
            if (!ticketService.canUserAccessTicket(ticketId, user)) {
                throw new IllegalArgumentException("Access denied: You don't have permission to upload attachments to this ticket");
            }

            // Validate file
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("File cannot be empty");
            }

            if (file.getSize() > maxFileSize) {
                throw new IllegalArgumentException("File size exceeds maximum allowed size of " + (maxFileSize / 1024 / 1024) + "MB");
            }

            // Get ticket
            Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

            // Generate unique filename
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown");
            String fileExtension = "";
            if (originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            // Create ticket-specific directory
            Path ticketPath = uploadPath.resolve("ticket-" + ticketId);
            Files.createDirectories(ticketPath);

            // Save file
            Path targetLocation = ticketPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Create attachment record
            Attachment attachment = Attachment.builder()
                .fileName(uniqueFileName)
                .originalFileName(originalFileName)
                .filePath(targetLocation.toString())
                .contentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
                .fileSize(file.getSize())
                .ticket(ticket)
                .uploadedBy(user)
                .build();

            attachment = attachmentRepository.save(attachment);
            
            log.info("File {} uploaded successfully to ticket {} by user {}", originalFileName, ticketId, user.getUsername());
            return convertToResponse(attachment);

        } catch (IOException ex) {
            log.error("Error uploading file: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to upload file: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Unexpected error during file upload: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to upload file: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Resource downloadAttachment(Long ticketId, Long attachmentId, User user) {
        // Validate user can access ticket
        if (!ticketService.canUserAccessTicket(ticketId, user)) {
            throw new IllegalArgumentException("Access denied: You don't have permission to download attachments from this ticket");
        }

        Attachment attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + attachmentId));

        // Validate attachment belongs to the ticket
        if (!attachment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Attachment does not belong to this ticket");
        }

        try {
            Path filePath = Paths.get(attachment.getFilePath()).toAbsolutePath().normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File not found: " + 
                    (attachment.getOriginalFileName() != null ? attachment.getOriginalFileName() : attachment.getFileName()));
            }
        } catch (MalformedURLException ex) {
            log.error("Error downloading file: {}", ex.getMessage());
            throw new RuntimeException("File not found: " + 
                (attachment.getOriginalFileName() != null ? attachment.getOriginalFileName() : attachment.getFileName()));
        }
    }

    public void deleteAttachment(Long ticketId, Long attachmentId, User user) {
        // Validate user can access ticket
        if (!ticketService.canUserAccessTicket(ticketId, user)) {
            throw new IllegalArgumentException("Access denied: You don't have permission to delete attachments from this ticket");
        }

        Attachment attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + attachmentId));

        // Validate attachment belongs to the ticket
        if (!attachment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Attachment does not belong to this ticket");
        }

        // Only attachment uploader or admin can delete
        if (!attachment.getUploadedBy().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Access denied: You can only delete your own attachments");
        }

        try {
            // Delete physical file
            Path filePath = Paths.get(attachment.getFilePath());
            Files.deleteIfExists(filePath);
            
            // Delete database record
            attachmentRepository.delete(attachment);
            
            log.info("Attachment {} deleted from ticket {} by user {}", 
                (attachment.getOriginalFileName() != null ? attachment.getOriginalFileName() : attachment.getFileName()), 
                ticketId, user.getUsername());
                
        } catch (IOException ex) {
            log.error("Error deleting file: {}", ex.getMessage());
            // Still delete the database record even if file deletion fails
            attachmentRepository.delete(attachment);
        }
    }

    private AttachmentResponse convertToResponse(Attachment attachment) {
        return AttachmentResponse.builder()
            .id(attachment.getId())
            .fileName(attachment.getOriginalFileName() != null ? attachment.getOriginalFileName() : attachment.getFileName())
            .fileType(attachment.getContentType())
            .fileSize(attachment.getFileSize())
            .uploadedBy(UserResponse.builder()
                .id(attachment.getUploadedBy().getId())
                .username(attachment.getUploadedBy().getUsername())
                .email(attachment.getUploadedBy().getEmail())
                .fullName(attachment.getUploadedBy().getFullName())
                .role(attachment.getUploadedBy().getRole())
                .active(attachment.getUploadedBy().getActive())
                .createdAt(attachment.getUploadedBy().getCreatedAt())
                .build())
            .uploadedAt(attachment.getCreatedAt())
            .build();
    }
}
