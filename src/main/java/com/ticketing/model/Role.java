package com.ticketing.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User roles in the system")
public enum Role {
    @Schema(description = "Regular user who can create and manage their own tickets")
    USER,
    
    @Schema(description = "Support agent who can handle and manage assigned tickets")
    SUPPORT_AGENT,
    
    @Schema(description = "Administrator with full system access")
    ADMIN
}