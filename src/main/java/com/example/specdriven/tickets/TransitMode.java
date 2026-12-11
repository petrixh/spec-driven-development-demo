package com.example.specdriven.tickets;

/**
 * Transit mode of a ticket. Each mode has a signature color and emoji,
 * per design.md §3 and design-system.md §2/§10.
 */
public enum TransitMode {

    BUS("Bus", "🚌", "mode-bus"),
    TRAIN("Train", "🚆", "mode-train"),
    METRO("Metro", "🚇", "mode-metro"),
    FERRY("Ferry", "⛴️", "mode-ferry");

    private final String label;
    private final String emoji;
    private final String cssClass;

    TransitMode(String label, String emoji, String cssClass) {
        this.label = label;
        this.emoji = emoji;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getEmoji() {
        return emoji;
    }

    /** CSS class applying the mode's signature color (card border, badges, price). */
    public String getCssClass() {
        return cssClass;
    }
}