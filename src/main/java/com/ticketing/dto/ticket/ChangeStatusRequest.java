package com.ticketing.dto.ticket;

import com.ticketing.model.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeStatusRequest {
    @NotNull(message = "Status is required")
    private TicketStatus status;
}