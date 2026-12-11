package com.example.specdriven.tickets;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * UC-001: Browse Tickets — landing page with a mode filter bar and a grid
 * of ticket cards. Tapping a card navigates to the detail page (UC-002).
 */
@Route("")
@PageTitle("Transit Tickets | Quick Transit")
public class TicketBrowseView extends Div {

    private static final String ALL_LABEL = "All";

    private final TicketService ticketService;
    private final Div filterBar = new Div();
    private final Div ticketGrid = new Div();

    /** Selected filter; null means "All" (BR-03: default on load). */
    private TransitMode activeMode;

    public TicketBrowseView(TicketService ticketService) {
        this.ticketService = ticketService;

        add(new AppNavBar("browse"));

        Div page = new Div();
        page.addClassName("page-container");

        Div header = new Div();
        header.addClassName("browse-header");
        H1 title = new H1("Transit Tickets");
        title.addClassName("browse-title");
        Paragraph subtitle = new Paragraph("Find and purchase your ride");
        subtitle.addClassName("browse-subtitle");
        header.add(title, subtitle);

        filterBar.addClassName("filter-bar");
        ticketGrid.addClassName("ticket-grid");

        page.add(header, filterBar, ticketGrid);
        add(page);

        renderFilterBar();
        renderGrid();
    }

    private void renderFilterBar() {
        filterBar.removeAll();
        filterBar.add(filterButton(ALL_LABEL, null));
        for (TransitMode mode : TransitMode.values()) {
            filterBar.add(filterButton(mode.getLabel(), mode));
        }
    }

    private NativeButton filterButton(String label, TransitMode mode) {
        NativeButton button = new NativeButton(label);
        button.addClassName("filter-btn");
        if (mode == activeMode) {
            button.addClassName("active");
        }
        button.addClickListener(e -> {
            activeMode = mode;
            renderFilterBar();
            renderGrid();
        });
        return button;
    }

    private void renderGrid() {
        ticketGrid.removeAll();
        for (Ticket ticket : ticketService.getTickets(activeMode)) {
            ticketGrid.add(createTicketCard(ticket));
        }
    }

    private Div createTicketCard(Ticket ticket) {
        TransitMode mode = ticket.getTransitMode();

        Span icon = new Span(mode.getEmoji());
        icon.addClassName("ticket-card-icon");

        Div name = new Div(ticket.getName());
        name.addClassName("ticket-card-name");

        Span modeBadge = new Span(mode.getLabel());
        modeBadge.addClassName("badge");
        modeBadge.addClassName("badge-mode");
        modeBadge.addClassName(mode.name().toLowerCase());

        Span typeBadge = new Span(ticket.getTicketType().getLabel());
        typeBadge.addClassName("badge");
        typeBadge.addClassName("badge-type");

        Div badges = new Div(modeBadge, typeBadge);
        badges.addClassName("badge-row");

        Span price = new Span(Format.money(ticket.getPrice()));
        price.addClassName("ticket-card-price");
        price.addClassName(mode.getCssClass());

        Div card = new Div(icon, name, badges, price);
        card.addClassName("ticket-card");
        card.addClassName(mode.getCssClass());
        card.getElement().setAttribute("aria-label", "View details for " + ticket.getName());
        card.addClickListener(e -> UI.getCurrent().navigate("/ticket/" + ticket.getId()));
        return card;
    }

}