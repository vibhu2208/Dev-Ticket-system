package com.ticketing.repository;

import com.ticketing.model.Priority;
import com.ticketing.model.Ticket;
import com.ticketing.model.TicketStatus;
import com.ticketing.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // User's own tickets
    Page<Ticket> findByCreatedByOrderByCreatedAtDesc(User user, Pageable pageable);
    
    // Assigned tickets for support agents  
    Page<Ticket> findByAssignedToOrderByCreatedAtDesc(User user, Pageable pageable);
    
    // Admin queries - all tickets with filters
    Page<Ticket> findByStatusOrderByCreatedAtDesc(TicketStatus status, Pageable pageable);
    Page<Ticket> findByPriorityOrderByCreatedAtDesc(Priority priority, Pageable pageable);
    
    // Search and filter
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:search IS NULL OR " +
           "  t.subject LIKE CONCAT('%', :search, '%') OR " +
           "  t.description LIKE CONCAT('%', :search, '%') OR " +
           "  UPPER(t.subject) LIKE UPPER(CONCAT('%', :search, '%')) OR " +
           "  UPPER(t.description) LIKE UPPER(CONCAT('%', :search, '%'))" +
           ") AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:userId IS NULL OR t.createdBy.id = :userId) AND " +
           "(:agentId IS NULL OR t.assignedTo.id = :agentId)")
    Page<Ticket> searchAndFilterTickets(@Param("search") String search, 
                                       @Param("status") TicketStatus status,
                                       @Param("priority") Priority priority,
                                       @Param("userId") Long userId,
                                       @Param("agentId") Long agentId,
                                       Pageable pageable);
    
    // User's tickets with filters
    @Query("SELECT t FROM Ticket t WHERE t.createdBy = :user AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) " +
           "ORDER BY t.createdAt DESC")
    Page<Ticket> findUserTicketsWithFilters(@Param("user") User user,
                                           @Param("status") TicketStatus status,
                                           @Param("priority") Priority priority,
                                           Pageable pageable);
    
    // Assigned tickets with filters
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo = :user AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) " +
           "ORDER BY t.createdAt DESC")
    Page<Ticket> findAssignedTicketsWithFilters(@Param("user") User user,
                                               @Param("status") TicketStatus status,
                                               @Param("priority") Priority priority,
                                               Pageable pageable);
    
    // Unassigned tickets
    List<Ticket> findByAssignedToIsNullAndStatusNot(TicketStatus status);
    
    // Statistics
    long countByStatus(TicketStatus status);
    long countByPriority(Priority priority);
    long countByCreatedByAndStatus(User user, TicketStatus status);
    long countByAssignedToAndStatus(User user, TicketStatus status);
    long countByAssignedToIsNull();
    long countByCreatedBy(User user);
    long countByAssignedTo(User user);
}