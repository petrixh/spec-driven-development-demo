package com.example.specdriven.tickets;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Optional;
import java.util.UUID;

/**
 * UC-005: Lookup Purchase — enter a confirmation code (UUID) to view a past
 * purchase. Invalid UUIDs and unknown codes show inline errors without
 * redirecting (BR-02, BR-03); the input retains its value on errors.
 */
@Route("lookup")
@PageTitle("Look Up Purchase | Quick Transit")
public class TicketLookupView extends Div {

    private final PurchaseService purchaseService;

    private final TextField codeField = new TextField();
    private final Button lookupButton = new Button("Look Up");
    private final Div errorBox = new Div();
    private final Div inputArea = new Div();
    private final Div resultArea = new Div();

    public TicketLookupView(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;

        add(new AppNavBar("lookup"));

        Div page = new Div();
        page.addClassName("confirmation-container");

        inputArea.add(buildHeader(), buildInput());
        resultArea.setVisible(false);
        page.add(inputArea, resultArea);
        add(page);
    }

    private Div buildHeader() {
        H1 title = new H1("Look Up Purchase");
        title.addClassName("page-title");
        Paragraph subtitle = new Paragraph("Enter your confirmation code to view ticket details");
        subtitle.addClassName("page-subtitle");
        Div header = new Div(title, subtitle);
        header.addClassName("lookup-header");
        return header;
    }

    private Div buildInput() {
        codeField.setPlaceholder("e.g. 550e8400-e29b-41d4-a716-446655440000");
        codeField.addClassName("form-field");
        codeField.setValueChangeMode(ValueChangeMode.EAGER);
        codeField.addValueChangeListener(e ->
                lookupButton.setEnabled(!e.getValue().isBlank()));

        errorBox.addClassName("form-error");
        errorBox.setVisible(false);

        lookupButton.addThemeNames("primary");
        lookupButton.addClassName("cta-button");
        lookupButton.setEnabled(false);
        lookupButton.addClickListener(e -> lookUp());

        Div area = new Div(codeField, errorBox, lookupButton);
        area.addClassName("lookup-input-card");
        return area;
    }

    private void lookUp() {
        String raw = codeField.getValue().trim();

        UUID code;
        try {
            code = UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            showError("Please enter a valid confirmation code");
            return;
        }

        Optional<PurchaseOrder> order = purchaseService.findByConfirmationCode(code);
        if (order.isEmpty()) {
            showError("No purchase found for this confirmation code");
            return;
        }

        showError(null);
        resultArea.removeAll();
        resultArea.add(
                new PurchaseSummary(order.get()),
                createSecondaryButton("Buy Another Ticket", () ->
                        UI.getCurrent().navigate(TicketBrowseView.class)),
                createSecondaryButton("Look Up Another", this::showInput));
        inputArea.setVisible(false);
        resultArea.setVisible(true);
    }

    private void showError(String message) {
        if (message == null) {
            errorBox.setText("");
            errorBox.setVisible(false);
            return;
        }
        errorBox.setText(message);
        errorBox.setVisible(true);
    }

    private void showInput() {
        resultArea.removeAll();
        resultArea.setVisible(false);
        inputArea.setVisible(true);
    }

    private NativeButton createSecondaryButton(String label, Runnable action) {
        NativeButton button = new NativeButton(label);
        button.addClassName("secondary-button");
        button.addClickListener(e -> action.run());
        return button;
    }
}