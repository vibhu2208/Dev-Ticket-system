package com.ticketing.service;

import com.ticketing.dto.ticket.*;
import com.ticketing.exception.ResourceNotFoundException;
import com.ticketing.model.*;
import com.ticketing.repository.TicketRepository;
import com.ticketing.repository.UserRepository;
import com.ticketing.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CommentService commentService;
    private final EmailService emailService;

    public TicketResponse createTicket(CreateTicketRequest request, User creator) {
        Ticket ticket = Ticket.builder()
            .subject(request.getSubject())
            .description(request.getDescription())
            .priority(request.getPriority())
            .status(TicketStatus.OPEN)
            .createdBy(creator)
            .build();

        ticket = ticketRepository.save(ticket);
        
        // Send email notification
        emailService.sendTicketCreatedEmail(ticket);
        
        return convertToResponse(ticket);
    }

    public TicketResponse updateTicket(Long id, UpdateTicketRequest request, User user) {
        Ticket ticket = getTicketById(id);
        validateUserCanModifyTicket(ticket, user);

        if (request.getSubject() != null) {
            ticket.setSubject(request.getSubject());
        }
        if (request.getDescription() != null) {
            ticket.setDescription(request.getDescription());
        }
        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
        }
        if (request.getStatus() != null) {
            TicketStatus oldStatus = ticket.getStatus();
            validateStatusTransition(ticket.getStatus(), request.getStatus());
            updateTicketStatus(ticket, request.getStatus());
            
            // Send email notification for status change
            emailService.sendStatusChangedEmail(ticket, oldStatus);
            
            // Send resolved email if ticket is resolved
            if (request.getStatus() == TicketStatus.RESOLVED) {
                emailService.sendTicketResolvedEmail(ticket);
            }
        }
        if (request.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(request.getAssignedToId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getAssignedToId()));
            ticket.setAssignedTo(assignedTo);
        }

        ticket = ticketRepository.save(ticket);
        return convertToResponse(ticket);
    }

    public TicketResponse assignTicket(Long ticketId, Long agentId, User assignedBy) {
        Ticket ticket = getTicketById(ticketId);
        User agent = userRepository.findById(agentId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + agentId));

        if (agent.getRole() != Role.SUPPORT_AGENT && agent.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("User must be a support agent or admin to be assigned tickets");
        }

        ticket.setAssignedTo(agent);
        ticket = ticketRepository.save(ticket);
        
        // Send email notification
        emailService.sendTicketAssignedEmail(ticket);
        
        return convertToResponse(ticket);
    }

    public TicketResponse changeStatus(Long ticketId, TicketStatus newStatus, User user) {
        Ticket ticket = getTicketById(ticketId);
        validateUserCanChangeStatus(ticket, user);
        validateStatusTransition(ticket.getStatus(), newStatus);

        TicketStatus oldStatus = ticket.getStatus();
        updateTicketStatus(ticket, newStatus);
        ticket = ticketRepository.save(ticket);
        
        // Send email notifications
        emailService.sendStatusChangedEmail(ticket, oldStatus);
        
        if (newStatus == TicketStatus.RESOLVED) {
            emailService.sendTicketResolvedEmail(ticket);
        }
        
        return convertToResponse(ticket);
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getUserTickets(User user, TicketStatus status, Priority priority, Pageable pageable) {
        try {
            log.debug("TicketService.getUserTickets called with user: {}, status: {}, priority: {}, pageable: {}", 
                      user != null ? user.getUsername() : "null", status, priority, pageable);
            
            Page<Ticket> tickets = ticketRepository.findUserTicketsWithFilters(user, status, priority, pageable);
            log.debug("Repository returned {} tickets", tickets.getTotalElements());
            
            Page<TicketResponse> result = tickets.map(this::convertToResponse);
            log.debug("Conversion completed successfully");
            
            return result;
        } catch (Exception e) {
            log.error("Error in getUserTickets: ", e);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getAssignedTickets(User agent, TicketStatus status, Priority priority, Pageable pageable) {
        Page<Ticket> tickets = ticketRepository.findAssignedTicketsWithFilters(agent, status, priority, pageable);
        return tickets.map(this::convertToResponse);
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(String search, TicketStatus status, Priority priority, 
                                            Long userId, Long agentId, Pageable pageable) {
        Page<Ticket> tickets = ticketRepository.searchAndFilterTickets(search, status, priority, userId, agentId, pageable);
        return tickets.map(this::convertToResponse);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long id, User user) {
        Ticket ticket = getTicketById(id);
        validateUserCanViewTicket(ticket, user);
        return convertToDetailedResponse(ticket);
    }

    private Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
    }

    private void validateUserCanViewTicket(Ticket ticket, User user) {
        if (!canUserViewTicket(ticket, user)) {
            throw new IllegalArgumentException("Access denied: You don't have permission to view this ticket");
        }
    }

    private void validateUserCanModifyTicket(Ticket ticket, User user) {
        if (user.getRole() == Role.ADMIN) {
            return; // Admin can modify any ticket
        }
        if (ticket.getCreatedBy().getId().equals(user.getId())) {
            return; // Users can modify their own tickets
        }
        if (ticket.getAssignedTo() != null && ticket.getAssignedTo().getId().equals(user.getId()) &&
            user.getRole() == Role.SUPPORT_AGENT) {
            return; // Support agents can modify assigned tickets
        }
        throw new IllegalArgumentException("Access denied: You don't have permission to modify this ticket");
    }

    private void validateUserCanChangeStatus(Ticket ticket, User user) {
        if (user.getRole() == Role.ADMIN) {
            return; // Admin can change any ticket status
        }
        if (ticket.getCreatedBy().getId().equals(user.getId()) ||
            (ticket.getAssignedTo() != null && ticket.getAssignedTo().getId().equals(user.getId()))) {
            return; // Users can change their own ticket status, agents can change assigned ticket status
        }
        throw new IllegalArgumentException("Access denied: You don't have permission to change this ticket status");
    }

    private void validateStatusTransition(TicketStatus currentStatus, TicketStatus newStatus) {
        // Define valid transitions
        switch (currentStatus) {
            case OPEN:
                if (newStatus != TicketStatus.IN_PROGRESS && newStatus != TicketStatus.CLOSED) {
                    throw new IllegalArgumentException("Invalid status transition from OPEN to " + newStatus);
                }
                break;
            case IN_PROGRESS:
                if (newStatus != TicketStatus.RESOLVED && newStatus != TicketStatus.OPEN && newStatus != TicketStatus.CLOSED) {
                    throw new IllegalArgumentException("Invalid status transition from IN_PROGRESS to " + newStatus);
                }
                break;
            case RESOLVED:
                if (newStatus != TicketStatus.CLOSED && newStatus != TicketStatus.IN_PROGRESS) {
                    throw new IllegalArgumentException("Invalid status transition from RESOLVED to " + newStatus);
                }
                break;
            case CLOSED:
                throw new IllegalArgumentException("Cannot transition from CLOSED status. Contact admin if needed.");
        }
    }

    private void updateTicketStatus(Ticket ticket, TicketStatus newStatus) {
        ticket.setStatus(newStatus);
        LocalDateTime now = LocalDateTime.now();
        
        switch (newStatus) {
            case RESOLVED:
                ticket.setResolvedAt(now);
                break;
            case CLOSED:
                ticket.setClosedAt(now);
                if (ticket.getResolvedAt() == null) {
                    ticket.setResolvedAt(now);
                }
                break;
        }
    }

    public TicketResponse convertToResponse(Ticket ticket) {
        return TicketResponse.builder()
            .id(ticket.getId())
            .subject(ticket.getSubject())
            .description(ticket.getDescription())
            .priority(ticket.getPriority())
            .status(ticket.getStatus())
            .createdBy(convertUserToResponse(ticket.getCreatedBy()))
            .assignedTo(ticket.getAssignedTo() != null ? convertUserToResponse(ticket.getAssignedTo()) : null)
            .createdAt(ticket.getCreatedAt())
            .updatedAt(ticket.getUpdatedAt())
            .resolvedAt(ticket.getResolvedAt())
            .closedAt(ticket.getClosedAt())
            .commentsCount(ticket.getComments().size())
            .attachmentsCount(ticket.getAttachments().size())
            .build();
    }

    private TicketResponse convertToDetailedResponse(Ticket ticket) {
        return TicketResponse.builder()
            .id(ticket.getId())
            .subject(ticket.getSubject())
            .description(ticket.getDescription())
            .priority(ticket.getPriority())
            .status(ticket.getStatus())
            .createdBy(convertUserToResponse(ticket.getCreatedBy()))
            .assignedTo(ticket.getAssignedTo() != null ? convertUserToResponse(ticket.getAssignedTo()) : null)
            .createdAt(ticket.getCreatedAt())
            .updatedAt(ticket.getUpdatedAt())
            .resolvedAt(ticket.getResolvedAt())
            .closedAt(ticket.getClosedAt())
            .comments(commentService.getTicketComments(ticket.getId()))
            .commentsCount(ticket.getComments().size())
            .attachmentsCount(ticket.getAttachments().size())
            .build();
    }

    public void deleteTicket(Long id, User user) {
        Ticket ticket = getTicketById(id);
        
        // Only admins can delete tickets
        if (user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Access denied: Only administrators can delete tickets");
        }
        
        // Check if ticket can be deleted (business rule to preserve audit trail)
        if (ticket.getStatus() == TicketStatus.CLOSED && !ticket.getComments().isEmpty()) {
            throw new IllegalArgumentException("Cannot delete closed tickets with comments. Archive instead.");
        }
        
        log.info("Deleting ticket with id: {} by admin: {}", id, user.getUsername());
        ticketRepository.delete(ticket);
    }

    public boolean canUserAccessTicket(Long ticketId, User user) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
        
        return canUserViewTicket(ticket, user);
    }

    private boolean canUserViewTicket(Ticket ticket, User user) {
        // Admin can access any ticket
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        
        // Support agents can access assigned tickets
        if (user.getRole() == Role.SUPPORT_AGENT && 
            ticket.getAssignedTo() != null && 
            ticket.getAssignedTo().getId().equals(user.getId())) {
            return true;
        }
        
        // Users can access their own tickets
        if (ticket.getCreatedBy().getId().equals(user.getId())) {
            return true;
        }
        
        return false;
    }

    private com.ticketing.dto.user.UserResponse convertUserToResponse(User user) {
        return com.ticketing.dto.user.UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(user.getRole())
            .active(user.getActive())
            .createdAt(user.getCreatedAt())
            .build();
    }
}