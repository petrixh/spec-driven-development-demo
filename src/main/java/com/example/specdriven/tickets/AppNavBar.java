package com.example.specdriven.tickets;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

/**
 * Desktop-only navigation bar with "QUICK TRANSIT" branding
 * (design.md §3). Hidden on mobile/tablet via CSS.
 */
public class AppNavBar extends Div {

    public AppNavBar(String activePage) {
        addClassName("app-nav");

        Span brand = new Span("QUICK TRANSIT");
        brand.addClassName("app-nav-brand");
        add(brand);

        add(navLink("Browse", "/", "browse", activePage));
        add(navLink("Lookup", "/lookup", "lookup", activePage));
        // Detail/Checkout/Confirmation need URL parameters, so they have no
        // static nav link; they are reached through the purchase flow.
    }

    private Anchor navLink(String label, String href, String id, String activePage) {
        Anchor link = new Anchor(href, label);
        link.addClassName("app-nav-link");
        if (id.equals(activePage)) {
            link.addClassName("active");
        }
        return link;
    }

    /**
     * Back navigation link (design-system §5.12). Short label ("← Back") on
     * mobile, long label ("← Back to …") on desktop, per the design
     * screenshots and verification records.
     */
    public static Anchor backLink(String href, String longText) {
        Anchor link = new Anchor(href);
        link.addClassName("back-link");
        Span shortLabel = new Span("← Back");
        shortLabel.addClassName("back-short");
        Span longLabel = new Span("← " + longText);
        longLabel.addClassName("back-long");
        link.add(shortLabel, longLabel);
        return link;
    }
}