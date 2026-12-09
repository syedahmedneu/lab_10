package com.mycompany.lab_10.model;

/**
 * Slot life cycle: created as a draft, published open, booked by one clinic, or withdrawn.
 *
 * @author syedahmed
 * @version 1.0
 */
public enum SlotStatus {
    /** Created but not yet visible to clinics. */
    DRAFT,
    /** Published and visible to every clinic. */
    OPEN,
    /** Taken by exactly one clinic. */
    BOOKED,
    /** Removed by the agency, for example because of leave. */
    WITHDRAWN
}
