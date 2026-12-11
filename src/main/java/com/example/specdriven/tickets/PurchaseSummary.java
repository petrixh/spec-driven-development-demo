package com.example.specdriven.tickets;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

/**
 * Shared purchase result display used by UC-004 (Confirmation) and
 * UC-005 (Lookup): confirmation code box + label/value details list.
 */
public class PurchaseSummary extends Div {

    public PurchaseSummary(PurchaseOrder order) {
        add(createCodeBox(order.getConfirmationCode()), createDetailsList(order));
    }

    private Div createCodeBox(java.util.UUID code) {
        Span label = new Span("CONFIRMATION CODE");
        label.addClassName("confirmation-code-label");
        Span value = new Span(code.toString());
        value.addClassName("confirmation-code-value");
        Div box = new Div(label, value);
        box.addClassName("confirmation-code-box");
        return box;
    }

    private Div createDetailsList(PurchaseOrder order) {
        Ticket ticket = order.getTicket();
        String modeLine = ticket.getTransitMode().getLabel() + " · "
                + ticket.getTicketType().getLabel();

        Div list = new Div(
                detailsRow("Ticket", ticket.getName()),
                detailsRow("Mode", modeLine),
                detailsRow("Quantity", String.valueOf(order.getQuantity())),
                detailsRow("Total", Format.money(order.getTotalPrice())),
                detailsRow("Card", "**** **** **** " + order.getCardLastFour()),
                detailsRow("Purchased", Format.purchasedAt(order.getPurchasedAt())));
        list.addClassName("details-list");
        return list;
    }

    private static Div detailsRow(String label, String value) {
        Span labelSpan = new Span(label);
        labelSpan.addClassName("details-row-label");
        Span valueSpan = new Span(value);
        valueSpan.addClassName("details-row-value");
        Div row = new Div(labelSpan, valueSpan);
        row.addClassName("details-row");
        return row;
    }
}