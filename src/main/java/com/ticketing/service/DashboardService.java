package com.ticketing.service;

import com.ticketing.dto.dashboard.DashboardStats;
import com.ticketing.model.Priority;
import com.ticketing.model.Role;
import com.ticketing.model.TicketStatus;
import com.ticketing.model.User;
import com.ticketing.repository.TicketRepository;
import com.ticketing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public DashboardStats getDashboardStats(User user) {
        DashboardStats.DashboardStatsBuilder statsBuilder = DashboardStats.builder();

        // User's own tickets
        Map<String, Long> myTickets = new HashMap<>();
        myTickets.put("open", ticketRepository.countByCreatedByAndStatus(user, TicketStatus.OPEN));
        myTickets.put("inProgress", ticketRepository.countByCreatedByAndStatus(user, TicketStatus.IN_PROGRESS));
        myTickets.put("resolved", ticketRepository.countByCreatedByAndStatus(user, TicketStatus.RESOLVED));
        myTickets.put("closed", ticketRepository.countByCreatedByAndStatus(user, TicketStatus.CLOSED));
        statsBuilder.myTickets(myTickets);

        // Role-specific stats
        if (user.getRole() == Role.SUPPORT_AGENT || user.getRole() == Role.ADMIN) {
            // Assigned tickets
            Map<String, Long> assignedTickets = new HashMap<>();
            assignedTickets.put("open", ticketRepository.countByAssignedToAndStatus(user, TicketStatus.OPEN));
            assignedTickets.put("inProgress", ticketRepository.countByAssignedToAndStatus(user, TicketStatus.IN_PROGRESS));
            assignedTickets.put("resolved", ticketRepository.countByAssignedToAndStatus(user, TicketStatus.RESOLVED));
            statsBuilder.assignedTickets(assignedTickets);
        }

        if (user.getRole() == Role.ADMIN) {
            // Total tickets
            Map<String, Long> totalTickets = new HashMap<>();
            totalTickets.put("open", ticketRepository.countByStatus(TicketStatus.OPEN));
            totalTickets.put("inProgress", ticketRepository.countByStatus(TicketStatus.IN_PROGRESS));
            totalTickets.put("resolved", ticketRepository.countByStatus(TicketStatus.RESOLVED));
            totalTickets.put("closed", ticketRepository.countByStatus(TicketStatus.CLOSED));
            statsBuilder.totalTickets(totalTickets);

            // Total users
            Map<String, Object> totalUsers = new HashMap<>();
            totalUsers.put("active", userRepository.countByActiveTrue());
            totalUsers.put("inactive", userRepository.countByActiveFalse());
            
            Map<String, Long> byRole = new HashMap<>();
            byRole.put("user", userRepository.countByRole(Role.USER));
            byRole.put("supportAgent", userRepository.countByRole(Role.SUPPORT_AGENT));
            byRole.put("admin", userRepository.countByRole(Role.ADMIN));
            totalUsers.put("byRole", byRole);
            statsBuilder.totalUsers(totalUsers);

            // Unassigned tickets
            statsBuilder.unassignedTickets(ticketRepository.countByAssignedToIsNull());

            // Tickets by priority
            Map<String, Long> ticketsByPriority = new HashMap<>();
            ticketsByPriority.put("low", ticketRepository.countByPriority(Priority.LOW));
            ticketsByPriority.put("medium", ticketRepository.countByPriority(Priority.MEDIUM));
            ticketsByPriority.put("high", ticketRepository.countByPriority(Priority.HIGH));
            ticketsByPriority.put("urgent", ticketRepository.countByPriority(Priority.URGENT));
            statsBuilder.ticketsByPriority(ticketsByPriority);

            // TODO: Calculate average resolution time
            statsBuilder.averageResolutionTime(0.0);
        }

        return statsBuilder.build();
    }
}