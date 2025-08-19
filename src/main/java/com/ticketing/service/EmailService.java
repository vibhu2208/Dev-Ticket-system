package com.ticketing.service;

import com.ticketing.model.Ticket;
import com.ticketing.model.TicketStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@ticketing.com}")
    private String fromEmail;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public void sendTicketCreatedEmail(Ticket ticket) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(ticket.getCreatedBy().getEmail());
            message.setSubject("Ticket #" + ticket.getId() + " - Created Successfully");
            
            String body = buildTicketCreatedEmailBody(ticket);
            message.setText(body);
            
            mailSender.send(message);
            log.info("Ticket created email sent to: {}", ticket.getCreatedBy().getEmail());
        } catch (Exception e) {
            log.error("Failed to send ticket created email: {}", e.getMessage());
        }
    }

    public void sendTicketAssignedEmail(Ticket ticket) {
        if (ticket.getAssignedTo() == null) return;
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(ticket.getAssignedTo().getEmail());
            message.setSubject("Ticket #" + ticket.getId() + " - Assigned to You");
            
            String body = buildTicketAssignedEmailBody(ticket);
            message.setText(body);
            
            mailSender.send(message);
            log.info("Ticket assigned email sent to: {}", ticket.getAssignedTo().getEmail());
        } catch (Exception e) {
            log.error("Failed to send ticket assigned email: {}", e.getMessage());
        }
    }

    public void sendStatusChangedEmail(Ticket ticket, TicketStatus oldStatus) {
        try {
            // Send to ticket creator
            SimpleMailMessage creatorMessage = new SimpleMailMessage();
            creatorMessage.setFrom(fromEmail);
            creatorMessage.setTo(ticket.getCreatedBy().getEmail());
            creatorMessage.setSubject("Ticket #" + ticket.getId() + " - Status Updated");
            
            String creatorBody = buildStatusChangedEmailBody(ticket, oldStatus, false);
            creatorMessage.setText(creatorBody);
            mailSender.send(creatorMessage);
            
            // Send to assigned agent if different from creator
            if (ticket.getAssignedTo() != null && 
                !ticket.getAssignedTo().getId().equals(ticket.getCreatedBy().getId())) {
                SimpleMailMessage agentMessage = new SimpleMailMessage();
                agentMessage.setFrom(fromEmail);
                agentMessage.setTo(ticket.getAssignedTo().getEmail());
                agentMessage.setSubject("Ticket #" + ticket.getId() + " - Status Updated");
                
                String agentBody = buildStatusChangedEmailBody(ticket, oldStatus, true);
                agentMessage.setText(agentBody);
                mailSender.send(agentMessage);
            }
            
            log.info("Status changed email sent for ticket: {}", ticket.getId());
        } catch (Exception e) {
            log.error("Failed to send status changed email: {}", e.getMessage());
        }
    }

    public void sendTicketResolvedEmail(Ticket ticket) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(ticket.getCreatedBy().getEmail());
            message.setSubject("Ticket #" + ticket.getId() + " - Resolved");
            
            String body = buildTicketResolvedEmailBody(ticket);
            message.setText(body);
            
            mailSender.send(message);
            log.info("Ticket resolved email sent to: {}", ticket.getCreatedBy().getEmail());
        } catch (Exception e) {
            log.error("Failed to send ticket resolved email: {}", e.getMessage());
        }
    }

    public void sendCommentAddedEmail(Ticket ticket, String commenterName) {
        try {
            // Send to ticket creator if they didn't add the comment
            if (!ticket.getCreatedBy().getFullName().equals(commenterName)) {
                SimpleMailMessage creatorMessage = new SimpleMailMessage();
                creatorMessage.setFrom(fromEmail);
                creatorMessage.setTo(ticket.getCreatedBy().getEmail());
                creatorMessage.setSubject("Ticket #" + ticket.getId() + " - New Comment Added");
                
                String creatorBody = buildCommentAddedEmailBody(ticket, commenterName, false);
                creatorMessage.setText(creatorBody);
                mailSender.send(creatorMessage);
            }
            
            // Send to assigned agent if they didn't add the comment and are different from creator
            if (ticket.getAssignedTo() != null && 
                !ticket.getAssignedTo().getFullName().equals(commenterName) &&
                !ticket.getAssignedTo().getId().equals(ticket.getCreatedBy().getId())) {
                SimpleMailMessage agentMessage = new SimpleMailMessage();
                agentMessage.setFrom(fromEmail);
                agentMessage.setTo(ticket.getAssignedTo().getEmail());
                agentMessage.setSubject("Ticket #" + ticket.getId() + " - New Comment Added");
                
                String agentBody = buildCommentAddedEmailBody(ticket, commenterName, true);
                agentMessage.setText(agentBody);
                mailSender.send(agentMessage);
            }
            
            log.info("Comment added email sent for ticket: {}", ticket.getId());
        } catch (Exception e) {
            log.error("Failed to send comment added email: {}", e.getMessage());
        }
    }

    private String buildTicketCreatedEmailBody(Ticket ticket) {
        return String.format("""
            Dear %s,
            
            Your ticket has been created successfully.
            
            Ticket Details:
            - ID: #%d
            - Subject: %s
            - Priority: %s
            - Status: %s
            - Created by: %s
            
            View ticket: %s/tickets/%d
            
            Best regards,
            Ticketing System
            """,
            ticket.getCreatedBy().getFullName(),
            ticket.getId(),
            ticket.getSubject(),
            ticket.getPriority(),
            ticket.getStatus(),
            ticket.getCreatedBy().getFullName(),
            baseUrl,
            ticket.getId()
        );
    }

    private String buildTicketAssignedEmailBody(Ticket ticket) {
        return String.format("""
            Dear %s,
            
            A ticket has been assigned to you.
            
            Ticket Details:
            - ID: #%d
            - Subject: %s
            - Priority: %s
            - Status: %s
            - Created by: %s
            - Assigned to: %s
            
            View ticket: %s/tickets/%d
            
            Best regards,
            Ticketing System
            """,
            ticket.getAssignedTo().getFullName(),
            ticket.getId(),
            ticket.getSubject(),
            ticket.getPriority(),
            ticket.getStatus(),
            ticket.getCreatedBy().getFullName(),
            ticket.getAssignedTo().getFullName(),
            baseUrl,
            ticket.getId()
        );
    }

    private String buildStatusChangedEmailBody(Ticket ticket, TicketStatus oldStatus, boolean isAgent) {
        String recipient = isAgent ? ticket.getAssignedTo().getFullName() : ticket.getCreatedBy().getFullName();
        
        return String.format("""
            Dear %s,
            
            The status of ticket #%d has been updated.
            
            Ticket Details:
            - ID: #%d
            - Subject: %s
            - Priority: %s
            - Previous Status: %s
            - Current Status: %s
            - Created by: %s
            - Assigned to: %s
            
            View ticket: %s/tickets/%d
            
            Best regards,
            Ticketing System
            """,
            recipient,
            ticket.getId(),
            ticket.getId(),
            ticket.getSubject(),
            ticket.getPriority(),
            oldStatus,
            ticket.getStatus(),
            ticket.getCreatedBy().getFullName(),
            ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : "Unassigned",
            baseUrl,
            ticket.getId()
        );
    }

    private String buildTicketResolvedEmailBody(Ticket ticket) {
        return String.format("""
            Dear %s,
            
            Your ticket has been resolved.
            
            Ticket Details:
            - ID: #%d
            - Subject: %s
            - Priority: %s
            - Status: %s
            - Created by: %s
            - Resolved by: %s
            
            If you're satisfied with the resolution, please consider rating the ticket.
            
            View ticket: %s/tickets/%d
            
            Best regards,
            Ticketing System
            """,
            ticket.getCreatedBy().getFullName(),
            ticket.getId(),
            ticket.getSubject(),
            ticket.getPriority(),
            ticket.getStatus(),
            ticket.getCreatedBy().getFullName(),
            ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : "System",
            baseUrl,
            ticket.getId()
        );
    }

    private String buildCommentAddedEmailBody(Ticket ticket, String commenterName, boolean isAgent) {
        String recipient = isAgent ? ticket.getAssignedTo().getFullName() : ticket.getCreatedBy().getFullName();
        
        return String.format("""
            Dear %s,
            
            A new comment has been added to ticket #%d by %s.
            
            Ticket Details:
            - ID: #%d
            - Subject: %s
            - Priority: %s
            - Status: %s
            - Created by: %s
            - Assigned to: %s
            
            View ticket and comments: %s/tickets/%d
            
            Best regards,
            Ticketing System
            """,
            recipient,
            ticket.getId(),
            commenterName,
            ticket.getId(),
            ticket.getSubject(),
            ticket.getPriority(),
            ticket.getStatus(),
            ticket.getCreatedBy().getFullName(),
            ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : "Unassigned",
            baseUrl,
            ticket.getId()
        );
    }
}