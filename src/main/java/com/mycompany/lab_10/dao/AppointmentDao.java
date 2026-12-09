package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Appointment;
import java.util.List;
import java.util.Optional;

/**
 * Data access for appointments. The slot id must be unique among appointments that are still booked.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface AppointmentDao {
    /**
     * @param a appointment without id
     * @return saved appointment
     * @throws com.mycompany.lab_10.service.BusinessRuleException if the slot already has a booked appointment
     */
    Appointment insert(Appointment a);

    /**
     * @param a changed appointment
     * @throws com.mycompany.lab_10.service.BusinessRuleException if the new slot is already taken
     */
    void update(Appointment a);

    /** @param id key @return the appointment if present */
    Optional<Appointment> findById(long id);

    /** @param slotId slot @return the appointment currently holding the slot, if any */
    Optional<Appointment> findActiveBySlot(long slotId);

    /** @param clinicId clinic @return that clinic's appointments */
    List<Appointment> findByClinic(long clinicId);

    /** @return every appointment */
    List<Appointment> findAll();
}
