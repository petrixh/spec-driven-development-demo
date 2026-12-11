package com.example.specdriven.tickets;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Business logic for browsing tickets. */
@Service
public class TicketService {

    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns all tickets, or only those of the given transit mode when a
     * mode is selected (null means the "All" filter, UC-001 BR-03).
     */
    public List<Ticket> getTickets(TransitMode mode) {
        if (mode == null) {
            return repository.findAllByOrderByIdAsc();
        }
        return repository.findByTransitModeOrderByIdAsc(mode);
    }

    public Optional<Ticket> getTicket(Long id) {
        return repository.findById(id);
    }
}