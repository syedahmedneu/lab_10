package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Payment;
import java.util.List;
import java.util.Optional;

/**
 * Data access for payments. There is at most one payment per appointment.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface PaymentDao {
    /** @param p payment without id @return saved payment */
    Payment insert(Payment p);

    /** @param appointmentId appointment @return its payment if present */
    Optional<Payment> findByAppointment(long appointmentId);

    /** @return every payment */
    List<Payment> findAll();
}
