package com.example.specdriven.tickets;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Shared display formatting helpers. */
public final class Format {

    private static final DateTimeFormatter PURCHASED_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.US);

    private Format() {
    }

    public static String money(BigDecimal amount) {
        return "$" + amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String purchasedAt(LocalDateTime dateTime) {
        return PURCHASED_FORMAT.format(dateTime);
    }
}