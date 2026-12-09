package com.mycompany.lab_10.model;

/**
 * Appointment life cycle. Everything except BOOKED is final.
 *
 * @author syedahmed
 * @version 1.0
 */
public enum AppointmentStatus {
    BOOKED, COMPLETED, CANCELLED, NO_SHOW
}
