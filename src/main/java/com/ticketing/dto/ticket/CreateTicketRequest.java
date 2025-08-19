package com.ticketing.dto.ticket;

import com.ticketing.model.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request object for creating a new ticket")
public class CreateTicketRequest {
    @Schema(description = "The subject/title of the ticket", example = "Login issue with mobile app")
    @NotBlank(message = "Subject is required")
    @Size(min = 1, max = 255, message = "Subject must be between 1 and 255 characters")
    private String subject;
    
    @Schema(description = "Detailed description of the ticket", example = "Unable to login to the mobile app. Getting 'Invalid credentials' error even with correct username and password.")
    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;
    
    @Schema(description = "Priority level of the ticket", example = "HIGH")
    @NotNull(message = "Priority is required")
    private Priority priority;
}