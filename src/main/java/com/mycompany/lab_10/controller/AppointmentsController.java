package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.service.Views.AppointmentView;
import com.mycompany.lab_10.service.Views.SlotView;
import java.util.List;

/**
 * Clinic appointments with reschedule and cancel.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AppointmentsController {

    private final Services services;
    private final User user;
    private List<AppointmentView> current = List.of();
    private List<SlotView> options = List.of();

    /**
     * @param services services
     * @param user     signed-in Receptionist
     */
    public AppointmentsController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return rows {code, patient, practitioner, when, fee, status} */
    public TableData load() {
        current = services.booking.clinicAppointments(user);
        Object[][] rows = current.stream().map(v -> new Object[] {v.appointment().code(), v.patient().name(),
            v.practitioner().name(), Formats.whenShort(v.slot()), Formats.money(v.slot().fee()),
            Formats.status(v.appointment().status())}).toArray(Object[][]::new);
        return new TableData(rows, current.stream().mapToLong(v -> v.appointment().id()).toArray());
    }

    /** @param row row index @return true if the appointment can still be changed */
    public boolean isBooked(int row) {
        return current.get(row).appointment().status() == AppointmentStatus.BOOKED;
    }

    /** @param row row index @return the appointment code */
    public String code(int row) {
        return current.get(row).appointment().code();
    }

    /** @param row row index @return the patient's name */
    public String patient(int row) {
        return current.get(row).patient().name();
    }

    /** @param row row index @return labels of open slots the appointment could move to */
    public String[] slotOptions(int row) {
        AppointmentView v = current.get(row);
        options = services.booking.openSlots(v.practitioner().specialty(), null, null);
        return options.stream().map(o -> o.slot().code() + "  " + Formats.whenLong(o.slot()) + "  "
                + o.practitioner().name()).toArray(String[]::new);
    }

    /** Cancels the appointment in a row. */
    public void cancel(int row) {
        services.booking.cancel(user, current.get(row).appointment().id());
    }

    /** Moves the appointment in a row to the chosen option. */
    public void reschedule(int row, int optionIndex) {
        if (optionIndex < 0 || optionIndex >= options.size()) {
            throw new com.mycompany.lab_10.service.BusinessRuleException("Choose a new slot.");
        }
        services.booking.reschedule(user, current.get(row).appointment().id(), options.get(optionIndex).slot().id());
    }
}
