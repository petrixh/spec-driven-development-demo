package com.example.specdriven.tickets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies UC-003 BR-06/BR-07 and UC-004/UC-005 lookup behavior. */
@SpringBootTest
class PurchaseServiceTest {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private PurchaseService purchaseService;

    @Test
    void purchaseStoresUuidCodeAndOnlyLastFourCardDigits() {
        Ticket ticket = ticketService.getTickets(null).get(0);

        PurchaseOrder order = purchaseService.purchase(ticket, 2, "4111 1111 1111 1111");

        assertThat(order.getConfirmationCode()).isNotNull();
        assertThat(order.getCardLastFour()).isEqualTo("1111");
        assertThat(order.getQuantity()).isEqualTo(2);
        assertThat(order.getTotalPrice())
                .isEqualByComparingTo(ticket.getPrice().multiply(BigDecimal.valueOf(2)));
        assertThat(purchaseService.findByConfirmationCode(order.getConfirmationCode())).isPresent();
    }

    @Test
    void unknownConfirmationCodeReturnsEmpty() {
        assertThat(purchaseService.findByConfirmationCode(UUID.randomUUID())).isEmpty();
    }
}