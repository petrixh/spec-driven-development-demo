package com.example.specdriven.tickets;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Populates the in-memory H2 database with sample ticket data on startup.
 * Enforces UC-001 BR-01/BR-02: every transit mode (Bus, Train, Metro, Ferry)
 * has both a single-ride and a day-pass ticket.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final TicketRepository repository;

    public DataSeeder(TicketRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.saveAll(List.of(
                newTicket("Bus Single Ride", "One-way trip on any city bus route.",
                        TransitMode.BUS, TicketType.SINGLE_RIDE, "2.50"),
                newTicket("Bus Day Pass", "Unlimited rides on city buses for one day.",
                        TransitMode.BUS, TicketType.DAY_PASS, "7.00"),
                newTicket("Train Single Ride", "One-way ride on regional train lines.",
                        TransitMode.TRAIN, TicketType.SINGLE_RIDE, "4.50"),
                newTicket("Train Day Pass", "Unlimited train rides for one day.",
                        TransitMode.TRAIN, TicketType.DAY_PASS, "12.00"),
                newTicket("Metro Single Ride", "One-way trip on the metro network.",
                        TransitMode.METRO, TicketType.SINGLE_RIDE, "3.00"),
                newTicket("Metro Day Pass", "Unlimited metro rides for one day.",
                        TransitMode.METRO, TicketType.DAY_PASS, "9.00"),
                newTicket("Ferry Single Ride", "One-way crossing on the harbor ferry.",
                        TransitMode.FERRY, TicketType.SINGLE_RIDE, "5.00"),
                newTicket("Ferry Day Pass", "Unlimited ferry crossings for one day.",
                        TransitMode.FERRY, TicketType.DAY_PASS, "14.00")));
    }

    private Ticket newTicket(String name, String description, TransitMode mode,
                             TicketType type, String price) {
        Ticket ticket = new Ticket();
        ticket.setName(name);
        ticket.setDescription(description);
        ticket.setTransitMode(mode);
        ticket.setTicketType(type);
        ticket.setPrice(new BigDecimal(price));
        return ticket;
    }
}