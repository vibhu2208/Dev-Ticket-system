package com.ticketing.dto.ticket;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignTicketRequest {
    @NotNull(message = "Assigned user ID is required")
    private Long assignedToId;
}