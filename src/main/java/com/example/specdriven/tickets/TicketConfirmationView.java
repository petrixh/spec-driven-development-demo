package com.example.specdriven.tickets;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.UUID;

/**
 * UC-004: Confirmation — success header, prominent UUID confirmation code,
 * and purchase details. Invalid or unknown codes redirect to browse (BR-04).
 */
@Route("confirmation/:confirmationCode")
@PageTitle("Purchase Confirmation | Quick Transit")
public class TicketConfirmationView extends Div implements BeforeEnterObserver {

    private final PurchaseService purchaseService;

    public TicketConfirmationView(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        PurchaseOrder order = event.getRouteParameters().get("confirmationCode")
                .flatMap(TicketConfirmationView::parseCode)
                .flatMap(purchaseService::findByConfirmationCode)
                .orElse(null);
        if (order == null) {
            event.forwardTo(TicketBrowseView.class);
            return;
        }
        render(order);
    }

    private static java.util.Optional<UUID> parseCode(String raw) {
        try {
            return java.util.Optional.of(UUID.fromString(raw));
        } catch (IllegalArgumentException e) {
            return java.util.Optional.empty();
        }
    }

    private void render(PurchaseOrder order) {
        removeAll();

        Div page = new Div();
        page.addClassName("confirmation-container");

        Span icon = new Span("✓");
        icon.addClassName("success-icon");

        Span heading = new Span("Purchase Successful!");
        heading.addClassName("success-heading");
        Div headingBlock = new Div(heading);

        Span subtitle = new Span("Show this code when boarding");
        subtitle.addClassName("success-subtitle");

        NativeButton buyAnother = new NativeButton("Buy Another Ticket");
        buyAnother.addClassName("secondary-button");
        buyAnother.addClickListener(e -> UI.getCurrent().navigate(TicketBrowseView.class));

        page.add(icon, headingBlock, subtitle, new PurchaseSummary(order), buyAnother);
        add(page);
    }
}