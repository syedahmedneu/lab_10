package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.service.Views.AppointmentView;
import java.time.LocalDate;
import java.util.List;

/**
 * A practitioner's appointments across clinics and recording of outcomes.
 *
 * @author syedahmed
 * @version 1.0
 */
public class MyAppointmentsController {

    /** Details shown for the selected appointment. */
    public record Detail(String code, String status, String patient, String patientLine, String clinicRoom,
            String time, String notes, boolean open) { }

    private final Services services;
    private final User user;
    private List<AppointmentView> current = List.of();

    /**
     * @param services services
     * @param user     signed-in practitioner
     */
    public MyAppointmentsController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /**
     * Loads appointments from today onwards.
     *
     * @param clinicFilter clinic name, or "All Clinics"
     * @return rows {when, patient, clinic, status}
     */
    public TableData load(String clinicFilter) {
        LocalDate today = LocalDate.now(services.clock);
        current = services.booking.practitionerAppointments(user, null).stream()
                .filter(v -> !v.slot().start().toLocalDate().isBefore(today))
                .filter(v -> "All Clinics".equals(clinicFilter) || v.clinic().name().equals(clinicFilter)).toList();
        Object[][] rows = current.stream().map(v -> new Object[] {Formats.whenLong(v.slot()),
            v.patient().name(), v.clinic().name(), Formats.status(v.appointment().status())})
                .toArray(Object[][]::new);
        return new TableData(rows, current.stream().mapToLong(v -> v.appointment().id()).toArray());
    }

    /** @return clinic filter choices */
    public String[] clinicChoices() {
        return java.util.stream.Stream.concat(java.util.stream.Stream.of("All Clinics"),
                services.accounts.clinics().stream().map(c -> c.name())).toArray(String[]::new);
    }

    /**
     * @param row row index in the last loaded table
     * @return its details
     */
    public Detail detail(int row) {
        AppointmentView v = current.get(row);
        return new Detail(v.appointment().code(), Formats.status(v.appointment().status()), v.patient().name(),
                "DOB: " + v.patient().dateOfBirth() + " • Patient ID: PT-" + (3000 + v.patient().id()),
                v.clinic().name(), Formats.times(v.slot()), v.appointment().notes(),
                v.appointment().status() == AppointmentStatus.BOOKED);
    }

    /**
     * Records the outcome of a session.
     *
     * @param row       row index in the last loaded table
     * @param completed true for Completed, false for No-Show
     * @param notes     consultation notes
     */
    public void record(int row, boolean completed, String notes) {
        services.booking.recordOutcome(user, current.get(row).appointment().id(),
                completed ? AppointmentStatus.COMPLETED : AppointmentStatus.NO_SHOW, notes);
    }
}
