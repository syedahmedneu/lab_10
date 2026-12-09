package com.mycompany.lab_10.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Simulated payment recorded for an appointment.
 *
 * @param id            primary key
 * @param appointmentId the appointment paid for (unique)
 * @param kind          payment method used
 * @param amount        full session fee recorded
 * @param reference     masked card number, insurance id or receipt note
 * @param paidAt        time recorded
 * @author syedahmed
 * @version 1.0
 */
public record Payment(long id, long appointmentId, PaymentKind kind, BigDecimal amount, String reference,
        LocalDateTime paidAt) {

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public Payment withId(long newId) {
        return new Payment(newId, appointmentId, kind, amount, reference, paidAt);
    }

    /**
     * @param appointment key of the saved appointment
     * @return copy pointing at the appointment
     */
    public Payment forAppointment(long appointment) {
        return new Payment(id, appointment, kind, amount, reference, paidAt);
    }
}
