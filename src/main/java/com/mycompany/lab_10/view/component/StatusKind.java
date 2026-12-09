package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Color;

/**
 * Visual styles for status chips (slots, appointments, equipment, accounts).
 *
 * @author syedahmed
 * @version 1.0
 */
public enum StatusKind {
    DRAFT("Draft", Theme.SECONDARY, Theme.OUTLINE_VARIANT),
    OPEN("Open", Theme.SUCCESS, Theme.SUCCESS_CONTAINER),
    BOOKED("Booked", Theme.BOOKED, Theme.BOOKED_CONTAINER),
    COMPLETED("Completed", Theme.SECONDARY, Theme.OUTLINE_VARIANT),
    CANCELLED("Cancelled", Theme.ERROR, Theme.ERROR_CONTAINER),
    NO_SHOW("No-Show", Theme.WARNING, Theme.WARNING_CONTAINER),
    WITHDRAWN("Withdrawn", Theme.ERROR, Theme.ERROR_CONTAINER),
    ACTIVE("Active", Theme.SUCCESS, Theme.SUCCESS_CONTAINER),
    INACTIVE("Inactive", Theme.SECONDARY, Theme.OUTLINE_VARIANT),
    ON_LEAVE("On Leave", Theme.WARNING, Theme.WARNING_CONTAINER),
    UNDER_REPAIR("Under Repair", Theme.WARNING, Theme.WARNING_CONTAINER),
    RESOLVED("Resolved", Theme.SUCCESS, Theme.SUCCESS_CONTAINER),
    OPERATIONAL("Operational", Theme.SUCCESS, Theme.SUCCESS_CONTAINER),
    FAULTY("Faulty", Theme.ERROR, Theme.ERROR_CONTAINER),
    PUBLISHED("Published", Theme.SUCCESS, Theme.SUCCESS_CONTAINER),
    ACTION_NEEDED("Action Needed", Theme.WARNING, Theme.WARNING_CONTAINER),
    PAID("Paid", Theme.SUCCESS, Theme.SUCCESS_CONTAINER);

    private final String label;
    private final Color foreground;
    private final Color background;

    StatusKind(String label, Color foreground, Color background) {
        this.label = label;
        this.foreground = foreground;
        this.background = background;
    }

    /** @return text shown in the chip */
    public String label() {
        return label;
    }

    /** @return text and dot colour */
    public Color foreground() {
        return foreground;
    }

    /** @return pill background colour */
    public Color background() {
        return background;
    }

    /**
     * Looks up a kind by its label.
     *
     * @param label text such as "Booked"
     * @return the matching kind, or {@code null} if none matches
     */
    public static StatusKind of(String label) {
        for (StatusKind k : values()) {
            if (k.label.equalsIgnoreCase(label)) {
                return k;
            }
        }
        return null;
    }
}
