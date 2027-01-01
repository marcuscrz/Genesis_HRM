package com.genesis.hrm.client.common;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** How values are written across the client. */
public final class Formats {

    /** Dates as Malaysians write them, e.g. 14/12/2026. */
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Shown in place of a missing value. */
    public static final String MISSING = "—";

    private Formats() {
    }

    public static String date(LocalDate date) {
        return date.format(DATE);
    }

    /** A date range such as "22/12/2026 – 24/12/2026", or a single date when both ends are the same. */
    public static String dateRange(LocalDate start, LocalDate end) {
        return start.equals(end) ? date(start) : date(start) + " – " + date(end);
    }

    /** "1 day", "3 days". */
    public static String days(int days) {
        return days + (days == 1 ? " day" : " days");
    }

    /** A long date such as "Friday, 1 January 2027". */
    public static String longDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH));
    }

    public static String orMissing(String value) {
        return value == null || value.isBlank() ? MISSING : value;
    }
}
