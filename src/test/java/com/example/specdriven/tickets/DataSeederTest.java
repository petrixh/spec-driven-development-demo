package com.example.specdriven.tickets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies UC-001 business rules BR-01 and BR-02 against the seeded data:
 * all four transit modes are present, each with a single-ride and day-pass ticket.
 */
@SpringBootTest
class DataSeederTest {

    @Autowired
    private TicketRepository repository;

    @Autowired
    private TicketService ticketService;

    @Test
    void seedsAllTransitModes() {
        List<TransitMode> seededModes = repository.findAll().stream()
                .map(Ticket::getTransitMode)
                .distinct()
                .toList();

        assertThat(seededModes).containsExactlyInAnyOrderElementsOf(List.of(TransitMode.values()));
    }

    @Test
    void everyModeHasSingleRideAndDayPass() {
        List<Ticket> tickets = repository.findAll();

        for (TransitMode mode : TransitMode.values()) {
            List<TicketType> types = tickets.stream()
                    .filter(ticket -> ticket.getTransitMode() == mode)
                    .map(Ticket::getTicketType)
                    .toList();

            assertThat(types)
                    .as("ticket types for mode %s", mode)
                    .containsExactlyInAnyOrder(TicketType.SINGLE_RIDE, TicketType.DAY_PASS);
        }
    }

    @Test
    void serviceReturnsAllTicketsByDefaultAndFiltersByMode() {
        assertThat(ticketService.getTickets(null)).hasSize(8);
        assertThat(ticketService.getTickets(TransitMode.BUS)).hasSize(2);
        assertThat(ticketService.getTickets(TransitMode.FERRY))
                .allMatch(ticket -> ticket.getTransitMode() == TransitMode.FERRY);
    }
}