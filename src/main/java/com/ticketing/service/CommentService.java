package com.ticketing.service;

import com.ticketing.dto.comment.CommentResponse;
import com.ticketing.dto.comment.CreateCommentRequest;
import com.ticketing.dto.comment.UpdateCommentRequest;
import com.ticketing.exception.ResourceNotFoundException;
import com.ticketing.model.Comment;
import com.ticketing.model.Role;
import com.ticketing.model.Ticket;
import com.ticketing.model.User;
import com.ticketing.repository.CommentRepository;
import com.ticketing.repository.TicketRepository;
import com.ticketing.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final EmailService emailService;

    public CommentResponse addComment(Long ticketId, CreateCommentRequest request, User user) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        Comment comment = Comment.builder()
            .ticket(ticket)
            .user(user)
            .commentText(request.getCommentText())
            .build();

        comment = commentRepository.save(comment);
        
        // Send email notification
        emailService.sendCommentAddedEmail(ticket, user.getFullName());
        
        return convertToResponse(comment);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getTicketComments(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        List<Comment> comments = commentRepository.findByTicketOrderByCreatedAtAsc(ticket);
        return comments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    public CommentResponse updateComment(Long ticketId, Long commentId, UpdateCommentRequest request, User user) {
        // Validate ticket exists
        ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
        
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));
        
        // Validate comment belongs to the ticket
        if (!comment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Comment does not belong to this ticket");
        }
        
        // Validate user can update comment (only comment author or admin)
        if (!comment.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Access denied: You can only update your own comments");
        }
        
        comment.setCommentText(request.getCommentText());
        comment = commentRepository.save(comment);
        
        log.info("Comment {} updated on ticket {} by user {}", commentId, ticketId, user.getUsername());
        return convertToResponse(comment);
    }

    public void deleteComment(Long ticketId, Long commentId, User user) {
        // Validate ticket exists
        ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
        
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));
        
        // Validate comment belongs to the ticket
        if (!comment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Comment does not belong to this ticket");
        }
        
        // Validate user can delete comment (only comment author or admin)
        if (!comment.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Access denied: You can only delete your own comments");
        }
        
        log.info("Deleting comment {} from ticket {} by user {}", commentId, ticketId, user.getUsername());
        commentRepository.delete(comment);
    }

    private CommentResponse convertToResponse(Comment comment) {
        return CommentResponse.builder()
            .id(comment.getId())
            .commentText(comment.getCommentText())
            .user(convertUserToResponse(comment.getUser()))
            .createdAt(comment.getCreatedAt())
            .build();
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