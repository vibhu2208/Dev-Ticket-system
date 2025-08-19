package com.ticketing.repository;

import com.ticketing.model.Attachment;
import com.ticketing.model.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByTicketOrderByCreatedAtAsc(Ticket ticket);
    
    Page<Attachment> findByTicketOrderByCreatedAtDesc(Ticket ticket, Pageable pageable);
    
    @Query("SELECT a FROM Attachment a WHERE a.id = :id AND a.ticket.id = :ticketId")
    Optional<Attachment> findByIdAndTicketId(@Param("id") Long id, @Param("ticketId") Long ticketId);
    
    long countByTicket(Ticket ticket);
}