package com.ticketing.dto.ticket;

import com.ticketing.model.Priority;
import com.ticketing.model.TicketStatus;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateTicketRequest {
    @Size(min = 1, max = 255, message = "Subject must be between 1 and 255 characters")
    private String subject;
    
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;
    
    private Priority priority;
    private TicketStatus status;
    private Long assignedToId;
}