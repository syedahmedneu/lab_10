package com.mycompany.lab_10.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A bookable time window owned by an agency practitioner.
 *
 * @param id             primary key
 * @param practitionerId owning practitioner
 * @param start          start time
 * @param end            end time
 * @param fee            fee charged for the session
 * @param status         current state
 * @author syedahmed
 * @version 1.0
 */
public record Slot(long id, long practitionerId, LocalDateTime start, LocalDateTime end, BigDecimal fee,
        SlotStatus status) {

    /**
     * @param value new status
     * @return copy with the status changed
     */
    public Slot withStatus(SlotStatus value) {
        return new Slot(id, practitionerId, start, end, fee, value);
    }

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public Slot withId(long newId) {
        return new Slot(newId, practitionerId, start, end, fee, status);
    }

    /**
     * @param otherStart start of the other window
     * @param otherEnd   end of the other window
     * @return true when the two windows share any time
     */
    public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return start.isBefore(otherEnd) && otherStart.isBefore(end);
    }

    /** @return display code such as CL-4091 */
    public String code() {
        return "CL-" + (4000 + id);
    }
}
