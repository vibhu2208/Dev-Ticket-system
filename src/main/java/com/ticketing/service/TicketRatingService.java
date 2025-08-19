package com.ticketing.service;

import com.ticketing.dto.rating.CreateRatingRequest;
import com.ticketing.dto.rating.RatingResponse;
import com.ticketing.exception.ResourceNotFoundException;
import com.ticketing.model.Ticket;
import com.ticketing.model.TicketRating;
import com.ticketing.model.TicketStatus;
import com.ticketing.model.User;
import com.ticketing.repository.TicketRatingRepository;
import com.ticketing.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketRatingService {

    private final TicketRatingRepository ratingRepository;
    private final TicketRepository ticketRepository;

    public RatingResponse createRating(Long ticketId, CreateRatingRequest request, User user) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        // Validate user can rate this ticket
        if (!ticket.getCreatedBy().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Only the ticket creator can rate the ticket");
        }

        // Validate ticket is resolved or closed
        if (ticket.getStatus() != TicketStatus.RESOLVED && ticket.getStatus() != TicketStatus.CLOSED) {
            throw new IllegalArgumentException("Can only rate resolved or closed tickets");
        }

        // Check if rating already exists
        if (ratingRepository.existsByTicket(ticket)) {
            throw new IllegalArgumentException("Rating already exists for this ticket");
        }

        TicketRating rating = TicketRating.builder()
            .ticket(ticket)
            .rating(request.getRating())
            .feedback(request.getFeedback())
            .createdBy(user)
            .build();

        rating = ratingRepository.save(rating);
        return convertToResponse(rating);
    }

    public RatingResponse updateRating(Long ticketId, CreateRatingRequest request, User user) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        TicketRating rating = ratingRepository.findByTicket(ticket)
            .orElseThrow(() -> new ResourceNotFoundException("Rating not found for ticket: " + ticketId));

        // Validate user can update this rating
        if (!rating.getCreatedBy().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Only the rating creator can update the rating");
        }

        rating.setRating(request.getRating());
        rating.setFeedback(request.getFeedback());

        rating = ratingRepository.save(rating);
        return convertToResponse(rating);
    }

    @Transactional(readOnly = true)
    public RatingResponse getRating(Long ticketId, User user) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        // Validate user can view this rating
        if (!ticket.getCreatedBy().getId().equals(user.getId()) && 
            (ticket.getAssignedTo() == null || !ticket.getAssignedTo().getId().equals(user.getId()))) {
            throw new IllegalArgumentException("Access denied: You don't have permission to view this rating");
        }

        TicketRating rating = ratingRepository.findByTicket(ticket)
            .orElseThrow(() -> new ResourceNotFoundException("Rating not found for ticket: " + ticketId));

        return convertToResponse(rating);
    }

    private RatingResponse convertToResponse(TicketRating rating) {
        return RatingResponse.builder()
            .id(rating.getId())
            .rating(rating.getRating())
            .feedback(rating.getFeedback())
            .createdBy(convertUserToResponse(rating.getCreatedBy()))
            .createdAt(rating.getCreatedAt())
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