package com.example.specdriven.tickets;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Purchase/order logic (UC-003, UC-004, UC-005).
 * Payment is always simulated as successful (UC-003 BR-05).
 */
@Service
public class PurchaseService {

    private final PurchaseRepository repository;

    public PurchaseService(PurchaseRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates and persists a purchase order. A UUID confirmation code is
     * generated (BR-06) and only the last four digits of the card number are
     * stored (BR-07).
     */
    public PurchaseOrder purchase(Ticket ticket, int quantity, String cardNumber) {
        String digits = cardNumber.replaceAll("\\D", "");
        String lastFour = digits.length() >= 4 ? digits.substring(digits.length() - 4) : digits;

        PurchaseOrder order = new PurchaseOrder();
        order.setConfirmationCode(UUID.randomUUID());
        order.setQuantity(quantity);
        order.setTotalPrice(ticket.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setCardLastFour(lastFour);
        order.setPurchasedAt(LocalDateTime.now());
        order.setTicket(ticket);
        return repository.save(order);
    }

    public Optional<PurchaseOrder> findByConfirmationCode(UUID code) {
        return repository.findByConfirmationCode(code);
    }
}