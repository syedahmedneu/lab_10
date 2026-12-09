package com.mycompany.lab_10.service;

import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.Payment;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.User;

/**
 * Read-only joins returned by services so views and controllers never touch several DAOs.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Views {

    private Views() {
    }

    /**
     * A slot with its practitioner.
     *
     * @param slot         the slot
     * @param practitioner owner
     */
    public record SlotView(Slot slot, User practitioner) { }

    /**
     * An appointment with everything needed to show it.
     *
     * @param appointment the appointment
     * @param slot        booked slot
     * @param patient     patient treated
     * @param practitioner treating practitioner
     * @param clinic      booking clinic
     * @param payment     recorded payment
     */
    public record AppointmentView(Appointment appointment, Slot slot, Patient patient, User practitioner,
            Enterprise clinic, Payment payment) { }

    /**
     * An appointment withdrawn by leave and the slot suggested instead.
     *
     * @param appointment withdrawn appointment
     * @param original    original slot
     * @param patient     patient affected
     * @param clinic      clinic notified
     * @param suggestion  nearest open slot with the same specialty, or {@code null}
     */
    public record LeaveImpact(Appointment appointment, Slot original, Patient patient, Enterprise clinic,
            Slot suggestion) { }
}
