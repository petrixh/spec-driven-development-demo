package com.example.specdriven.tickets;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * UC-003: Checkout — order summary plus a simulated credit card form.
 * The Purchase button stays disabled until all fields are valid (BR-01–BR-04).
 */
@Route("checkout/:ticketId/:quantity")
@PageTitle("Checkout | Quick Transit")
public class TicketCheckoutView extends Div implements BeforeEnterObserver {

    private static final Pattern EXPIRATION = Pattern.compile("(0[1-9]|1[0-2])/\\d{2}");
    private static final Pattern CVV = Pattern.compile("\\d{3}");
    private static final int CARD_LENGTH = 16;

    private final TicketService ticketService;
    private final PurchaseService purchaseService;

    private Ticket ticket;
    private int quantity;

    private final TextField nameField = new TextField("Cardholder Name");
    private final TextField cardField = new TextField("Card Number");
    private final TextField expirationField = new TextField("Expiration (MM/YY)");
    private final TextField cvvField = new TextField("CVV");
    private final Button purchaseButton = new Button("Purchase");

    public TicketCheckoutView(TicketService ticketService, PurchaseService purchaseService) {
        this.ticketService = ticketService;
        this.purchaseService = purchaseService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<Ticket> found = event.getRouteParameters().get("ticketId")
                .flatMap(TicketDetailView::parseId)
                .flatMap(ticketService::getTicket);
        if (found.isEmpty()) {
            event.forwardTo(TicketBrowseView.class);
            return;
        }
        int requested = event.getRouteParameters().get("quantity")
                .map(TicketCheckoutView::parseQuantity)
                .orElse(1);
        this.ticket = found.get();
        this.quantity = Math.max(1, Math.min(5, requested));
        render();
    }

    private static int parseQuantity(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void render() {
        removeAll();
        add(new AppNavBar(null));

        Div page = new Div();
        page.addClassName("page-container");
        page.add(AppNavBar.backLink("/ticket/" + ticket.getId(), "Back to Details"));

        H1 title = new H1("Checkout");
        title.addClassName("page-title");
        title.addClassName("checkout-title");
        page.add(title);

        Div layout = new Div();
        layout.addClassName("checkout-layout");
        layout.add(createSummaryCard(), createPaymentCard());

        page.add(layout);
        add(page);
    }

    private Div createSummaryCard() {
        TransitMode mode = ticket.getTransitMode();
        String modeLabel = mode.getLabel();
        String typeLabel = ticket.getTicketType().getLabel();
        String total = Format.money(
                ticket.getPrice().multiply(java.math.BigDecimal.valueOf(quantity)));

        Span sectionHeader = new Span("ORDER SUMMARY");
        sectionHeader.addClassName("section-header");

        // Mobile layout: name/subtitle/unit on the left, total on the right.
        Span summaryUnit = new Span("Unit: " + Format.money(ticket.getPrice()));
        summaryUnit.addClassName("summary-unit");
        Div summaryLeft = new Div(labeled(ticket.getName(), "summary-name"),
                labeled(modeLabel + " · " + typeLabel + " · Qty: " + quantity, "summary-sub"),
                summaryUnit);
        Span summaryTotal = new Span(total);
        summaryTotal.addClassName("summary-total");
        Div summaryMobile = new Div(summaryLeft, summaryTotal);
        summaryMobile.addClassName("summary-mobile");

        // Desktop layout: icon box, then quantity/unit-price rows, then total.
        Div iconBox = new Div(new Span(mode.getEmoji()));
        iconBox.addClassName("summary-icon-box");
        iconBox.addClassName(mode.getCssClass());
        Div iconText = new Div(labeled(ticket.getName(), "summary-name"),
                labeled(modeLabel + " · " + typeLabel, "summary-sub"));
        Div iconRow = new Div(iconBox, iconText);
        iconRow.addClassName("summary-icon-row");

        Div divider1 = new Div();
        divider1.addClassName("summary-divider");
        Div quantityRow = summaryRow("Quantity", String.valueOf(quantity));
        Div unitRow = summaryRow("Unit Price", Format.money(ticket.getPrice()));
        Div divider2 = new Div();
        divider2.addClassName("summary-divider");
        Div totalRow = new Div();
        Span totalLabel = new Span("Total");
        totalLabel.addClassName("summary-total-label");
        Span totalValue = new Span(total);
        totalValue.addClassName("summary-total");
        totalRow.add(totalLabel, totalValue);
        totalRow.addClassName("summary-total-row");

        Div summaryDesktop = new Div(iconRow, divider1, quantityRow, unitRow, divider2, totalRow);
        summaryDesktop.addClassName("summary-desktop");

        Div card = new Div(sectionHeader, summaryMobile, summaryDesktop);
        card.addClassName("summary-card");
        card.addClassName("checkout-summary");
        return card;
    }

    private Div summaryRow(String label, String value) {
        Div row = new Div(labeled(label, "summary-row-label"), labeled(value, "summary-row-value"));
        row.addClassName("summary-row");
        return row;
    }

    private static Span labeled(String text, String className) {
        Span span = new Span(text);
        span.addClassName(className);
        return span;
    }

    private Div createPaymentCard() {
        Span sectionHeader = new Span("PAYMENT DETAILS");
        sectionHeader.addClassName("section-header");

        nameField.addClassName("form-field");
        cardField.addClassName("form-field");
        expirationField.addClassName("form-field");
        cvvField.addClassName("form-field");

        // EAGER mode so formatting and Purchase-button validation update live
        nameField.setValueChangeMode(ValueChangeMode.EAGER);
        cardField.setValueChangeMode(ValueChangeMode.EAGER);
        expirationField.setValueChangeMode(ValueChangeMode.EAGER);
        cvvField.setValueChangeMode(ValueChangeMode.EAGER);

        nameField.addValueChangeListener(e -> validateForm());
        cardField.addValueChangeListener(e -> {
            if (e.isFromClient()) {
                String formatted = formatCardNumber(cardField.getValue());
                if (!formatted.equals(cardField.getValue())) {
                    cardField.setValue(formatted);
                }
            }
            validateForm();
        });
        expirationField.addValueChangeListener(e -> {
            if (e.isFromClient()) {
                String formatted = formatExpiration(expirationField.getValue());
                if (!formatted.equals(expirationField.getValue())) {
                    expirationField.setValue(formatted);
                }
            }
            validateForm();
        });
        cvvField.addValueChangeListener(e -> validateForm());

        Div inlineRow = new Div(expirationField, cvvField);
        inlineRow.addClassName("payment-row-inline");

        purchaseButton.addThemeNames("primary");
        purchaseButton.addClassName("cta-button");
        purchaseButton.setEnabled(false);
        purchaseButton.addClickListener(e -> completePurchase());

        Div card = new Div(sectionHeader, nameField, cardField, inlineRow, purchaseButton);
        card.addClassName("payment-card");
        card.addClassName("checkout-payment");
        return card;
    }

    private void completePurchase() {
        PurchaseOrder order = purchaseService.purchase(
                ticket, quantity, cardField.getValue());
        UI.getCurrent().navigate("/confirmation/" + order.getConfirmationCode());
    }

    private void validateForm() {
        boolean valid = !nameField.getValue().isBlank()
                && cardField.getValue().replaceAll("\\D", "").length() == CARD_LENGTH
                && EXPIRATION.matcher(expirationField.getValue()).matches()
                && CVV.matcher(cvvField.getValue()).matches();
        purchaseButton.setEnabled(valid);
    }

    /** Formats a card number as groups of four digits (max 16 digits). */
    static String formatCardNumber(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() > CARD_LENGTH) {
            digits = digits.substring(0, CARD_LENGTH);
        }
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(' ');
            }
            formatted.append(digits.charAt(i));
        }
        return formatted.toString();
    }

    /** Formats an expiration date as MM/YY (max 4 digits). */
    static String formatExpiration(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() > 4) {
            digits = digits.substring(0, 4);
        }
        if (digits.length() >= 2) {
            return digits.substring(0, 2) + "/" + digits.substring(2);
        }
        return digits;
    }
}