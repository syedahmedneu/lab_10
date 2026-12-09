package com.mycompany.lab_10.model;

import java.time.LocalDateTime;

/**
 * Joins a practitioner's slot to a clinic's patient. Exactly one payment belongs to each appointment.
 *
 * @param id        primary key
 * @param slotId    booked slot (unique across appointments that are still booked)
 * @param patientId patient treated
 * @param clinicId  booking clinic
 * @param status    current state
 * @param notes     consultation notes written by the practitioner
 * @param createdAt time the booking was recorded
 * @author syedahmed
 * @version 1.0
 */
public record Appointment(long id, long slotId, long patientId, long clinicId, AppointmentStatus status,
        String notes, LocalDateTime createdAt) {

    /**
     * @param value new status
     * @return copy with the status changed
     */
    public Appointment withStatus(AppointmentStatus value) {
        return new Appointment(id, slotId, patientId, clinicId, value, notes, createdAt);
    }

    /**
     * @param value consultation notes
     * @return copy with the notes set
     */
    public Appointment withNotes(String value) {
        return new Appointment(id, slotId, patientId, clinicId, status, value, createdAt);
    }

    /**
     * @param value new slot
     * @return copy moved to another slot
     */
    public Appointment withSlot(long value) {
        return new Appointment(id, value, patientId, clinicId, status, notes, createdAt);
    }

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public Appointment withId(long newId) {
        return new Appointment(newId, slotId, patientId, clinicId, status, notes, createdAt);
    }

    /** @return display code such as APT-2026-8841 */
    public String code() {
        return "APT-" + createdAt.getYear() + "-" + (8800 + id);
    }
}
