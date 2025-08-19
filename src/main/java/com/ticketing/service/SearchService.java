package com.ticketing.service;

import com.ticketing.dto.ticket.TicketResponse;
import com.ticketing.dto.user.UserResponse;
import com.ticketing.model.Priority;
import com.ticketing.model.Role;
import com.ticketing.model.TicketStatus;
import com.ticketing.model.User;
import com.ticketing.repository.TicketRepository;
import com.ticketing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class SearchService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final TicketService ticketService;

    public Page<TicketResponse> searchTickets(String query, TicketStatus status, Priority priority, 
                                            Long userId, Long agentId, User currentUser, Pageable pageable) {
        
        log.info("Searching tickets with query: '{}', status: {}, priority: {}, userId: {}, agentId: {} for user: {}", 
                query, status, priority, userId, agentId, currentUser.getUsername());
        
        // Normalize the search query
        String normalizedQuery = (query != null && !query.trim().isEmpty()) ? query.trim() : null;
        
        // Apply role-based filtering
        if (currentUser.getRole() == Role.USER) {
            // Users can only search their own tickets
            if (normalizedQuery != null) {
                return ticketRepository.searchAndFilterTickets(normalizedQuery, status, priority, currentUser.getId(), null, pageable)
                    .map(ticketService::convertToResponse);
            } else {
                return ticketRepository.findUserTicketsWithFilters(currentUser, status, priority, pageable)
                    .map(ticketService::convertToResponse);
            }
        } else if (currentUser.getRole() == Role.SUPPORT_AGENT) {
            // Support agents can search their assigned tickets and their own tickets
            if (agentId != null && !agentId.equals(currentUser.getId())) {
                // If searching for another agent's tickets, deny access
                return Page.empty(pageable);
            }
            // If no specific agent filter, search assigned tickets
            if (agentId == null) {
                agentId = currentUser.getId();
            }
        }
        
        // Admin can search all tickets with all filters
        return ticketRepository.searchAndFilterTickets(normalizedQuery, status, priority, userId, agentId, pageable)
            .map(ticketService::convertToResponse);
    }

    public Page<UserResponse> searchUsers(String query, Role role, Boolean active, Pageable pageable) {
        log.info("Searching users with query: '{}', role: {}, active: {}", query, role, active);
        
        // Normalize the search query
        String normalizedQuery = (query != null && !query.trim().isEmpty()) ? query.trim() : null;
        
        Page<User> users = userRepository.searchUsers(normalizedQuery, role, active, pageable);
        log.info("Found {} users matching criteria", users.getTotalElements());
        
        return users.map(userService::convertToResponse);
    }

    public Page<TicketResponse> searchUserTickets(User user, String query, TicketStatus status, 
                                                Priority priority, Pageable pageable) {
        // For user's own tickets, we can use a simpler search
        if (query != null && !query.trim().isEmpty()) {
            // If there's a search query, use the search method
            return ticketRepository.searchAndFilterTickets(query.trim(), status, priority, user.getId(), null, pageable)
                .map(ticketService::convertToResponse);
        } else {
            // If no search query, just filter by status and priority
            return ticketRepository.findUserTicketsWithFilters(user, status, priority, pageable)
                .map(ticketService::convertToResponse);
        }
    }

    public Page<TicketResponse> searchAssignedTickets(User agent, String query, TicketStatus status, 
                                                    Priority priority, Pageable pageable) {
        // For agent's assigned tickets
        if (query != null && !query.trim().isEmpty()) {
            // If there's a search query, use the search method
            return ticketRepository.searchAndFilterTickets(query.trim(), status, priority, null, agent.getId(), pageable)
                .map(ticketService::convertToResponse);
        } else {
            // If no search query, just filter by status and priority
            return ticketRepository.findAssignedTicketsWithFilters(agent, status, priority, pageable)
                .map(ticketService::convertToResponse);
        }
    }
}