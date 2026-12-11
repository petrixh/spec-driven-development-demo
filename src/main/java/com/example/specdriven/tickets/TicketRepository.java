package com.example.specdriven.tickets;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for tickets (Spring Data JPA). */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByOrderByIdAsc();

    List<Ticket> findByTransitModeOrderByIdAsc(TransitMode transitMode);
}