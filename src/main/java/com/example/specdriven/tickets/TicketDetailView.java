package com.example.specdriven.tickets;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.UI;

/**
 * UC-002: Ticket Detail — ticket info, quantity stepper (1–5), real-time
 * subtotal, and a CTA to checkout. Two-panel layout on desktop.
 */
@Route("ticket/:ticketId")
@PageTitle("Ticket Details | Quick Transit")
public class TicketDetailView extends Div implements BeforeEnterObserver {

    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 5;

    private final TicketService ticketService;

    private Ticket ticket;
    private int quantity = 1;
    private final Span quantityValue = new Span("1");
    private final Span subtotalValue = new Span();

    public TicketDetailView(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Ticket found = event.getRouteParameters().get("ticketId")
                .flatMap(TicketDetailView::parseId)
                .flatMap(ticketService::getTicket)
                .orElse(null);
        if (found == null) {
            event.forwardTo(TicketBrowseView.class);
            return;
        }
        this.ticket = found;
        render();
    }

    static java.util.Optional<Long> parseId(String raw) {
        try {
            return java.util.Optional.of(Long.parseLong(raw));
        } catch (NumberFormatException e) {
            return java.util.Optional.empty();
        }
    }

    private void render() {
        removeAll();
        add(new AppNavBar(null));

        Div page = new Div();
        page.addClassName("page-container");
        page.add(AppNavBar.backLink("/", "Back to Browse"));

        Div layout = new Div();
        layout.addClassName("detail-layout");
        layout.add(createInfoCard(), createPurchasePanel());

        page.add(layout);
        add(page);
    }

    private Div createInfoCard() {
        TransitMode mode = ticket.getTransitMode();

        Span emoji = new Span(mode.getEmoji());
        emoji.addClassName("detail-emoji");

        H2 title = new H2(ticket.getName());
        title.addClassName("detail-title");

        Span modeBadge = new Span(mode.getLabel());
        modeBadge.addClassName("badge");
        modeBadge.addClassName("badge-mode");
        modeBadge.addClassName(mode.name().toLowerCase());

        Span typeBadge = new Span(ticket.getTicketType().getLabel());
        typeBadge.addClassName("badge");
        typeBadge.addClassName("badge-type");

        Div badges = new Div(modeBadge, typeBadge);
        badges.addClassName("badge-row");

        Paragraph description = new Paragraph(ticket.getDescription());
        description.addClassName("detail-description");

        Span price = new Span(Format.money(ticket.getPrice()));
        price.addClassName("detail-price");
        Span priceUnit = new Span(" per ticket");
        priceUnit.addClassName("detail-price-unit");
        Div priceRow = new Div(price, priceUnit);

        Div card = new Div(emoji, title, badges, description, priceRow);
        card.addClassName("detail-card");
        return card;
    }

    private Div createPurchasePanel() {
        Span quantityLabel = new Span("Quantity");
        quantityLabel.addClassName("quantity-label");

        NativeButton minus = new NativeButton("−");
        minus.addClassName("stepper-btn");
        minus.addClickListener(e -> changeQuantity(-1));

        NativeButton plus = new NativeButton("+");
        plus.addClassName("stepper-btn");
        plus.addClickListener(e -> changeQuantity(1));

        quantityValue.addClassName("stepper-value");

        Div stepper = new Div(minus, quantityValue, plus);
        stepper.addClassName("quantity-stepper");

        Span subtotalLabel = new Span("SUBTOTAL");
        subtotalLabel.addClassName("subtotal-label");
        subtotalValue.addClassName("subtotal-value");
        Div subtotal = new Div(subtotalLabel, subtotalValue);
        subtotal.addClassName("subtotal-box");
        updateSubtotal();

        Button checkout = new Button("Continue to Checkout");
        checkout.addThemeNames("primary");
        checkout.addClassName("cta-button");
        checkout.addClickListener(e -> UI.getCurrent()
                .navigate("/checkout/" + ticket.getId() + "/" + quantity));

        Div panel = new Div(quantityLabel, stepper, subtotal, checkout);
        panel.addClassName("detail-card");
        return panel;
    }

    private void changeQuantity(int delta) {
        quantity = Math.max(MIN_QUANTITY, Math.min(MAX_QUANTITY, quantity + delta));
        quantityValue.setText(String.valueOf(quantity));
        updateSubtotal();
    }

    private void updateSubtotal() {
        subtotalValue.setText(Format.money(
                ticket.getPrice().multiply(java.math.BigDecimal.valueOf(quantity))));
    }
}