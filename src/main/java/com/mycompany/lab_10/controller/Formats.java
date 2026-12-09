package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.service.BusinessRuleException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Parsing of user input and formatting of values for display.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Formats {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

    private Formats() {
    }

    /**
     * @param text  text such as 2026-12-07
     * @param field field name for the error message
     * @return the date
     */
    public static LocalDate date(String text, String field) {
        try {
            return LocalDate.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessRuleException(field + " must be a date in the form yyyy-mm-dd.");
        }
    }

    /**
     * @param text  text such as 09:30
     * @param field field name for the error message
     * @return the time
     */
    public static LocalTime time(String text, String field) {
        try {
            return LocalTime.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessRuleException(field + " must be a time in the form HH:mm.");
        }
    }

    /**
     * @param text  amount text
     * @param field field name for the error message
     * @return the amount
     */
    public static BigDecimal decimal(String text, String field) {
        try {
            return new BigDecimal(text == null ? "" : text.trim().replace("$", ""));
        } catch (NumberFormatException ex) {
            throw new BusinessRuleException(field + " must be a number.");
        }
    }

    /**
     * @param text  whole number text
     * @param field field name for the error message
     * @return the number
     */
    public static int integer(String text, String field) {
        try {
            return Integer.parseInt(text == null ? "" : text.trim().replace("%", ""));
        } catch (NumberFormatException ex) {
            throw new BusinessRuleException(field + " must be a whole number.");
        }
    }

    /**
     * @param text text such as 08/29
     * @return the month
     */
    public static YearMonth expiry(String text) {
        try {
            return YearMonth.parse(text.trim(), DateTimeFormatter.ofPattern("MM/yy"));
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new BusinessRuleException("Card expiry must be in the form MM/YY.");
        }
    }

    /** @param v amount @return text such as $85.00 */
    public static String money(BigDecimal v) {
        return String.format("$%,.2f", v);
    }

    /** @param s slot @return text such as 09:30 - 10:00 */
    public static String times(Slot s) {
        return s.start().toLocalTime() + " - " + s.end().toLocalTime();
    }

    /** @param s slot @return text such as Mon 7 Dec 09:30 - 10:00 */
    public static String whenLong(Slot s) {
        return s.start().format(DAY) + " " + times(s);
    }

    /** @param s slot @return text such as Dec 7, 09:30-10:00 */
    public static String whenShort(Slot s) {
        return s.start().format(SHORT) + ", " + s.start().toLocalTime() + "-" + s.end().toLocalTime();
    }

    /** @param d day @return text such as Mon 7 Dec */
    public static String day(LocalDate d) {
        return d.format(DAY);
    }

    /** @param d day @return text such as Dec 7 */
    public static String shortDay(LocalDate d) {
        return d.format(SHORT);
    }

    /** @param pct value @return text such as 84.6% */
    public static String percent(double pct) {
        return String.format("%.1f%%", pct);
    }

    /** @param s status @return label used by status chips */
    public static String status(AppointmentStatus s) {
        return switch (s) {
            case BOOKED -> "Booked";
            case COMPLETED -> "Completed";
            case CANCELLED -> "Cancelled";
            case NO_SHOW -> "No-Show";
        };
    }
}
