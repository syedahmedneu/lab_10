package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.CardPayment;
import com.mycompany.lab_10.model.CashPayment;
import com.mycompany.lab_10.model.InsurancePayment;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.PaymentMethod;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.BusinessRuleException;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.service.Views.AppointmentView;
import com.mycompany.lab_10.service.Views.SlotView;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Stream;

/**
 * Live open-slot pool and the booking flow for a receptionist.
 *
 * @author syedahmed
 * @version 1.0
 */
public class OpenSlotsController {

    private final Services services;
    private final User user;
    private List<SlotView> current = List.of();
    private List<Patient> patients = List.of();

    /**
     * @param services services
     * @param user     signed-in Receptionist
     */
    public OpenSlotsController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return specialty filter choices */
    public String[] specialties() {
        return Stream.concat(Stream.of("All Specialties"), services.accounts.practitioners().stream()
                .map(User::specialty).distinct().sorted()).toArray(String[]::new);
    }

    /** @return practitioner filter choices */
    public String[] practitioners() {
        return Stream.concat(Stream.of("All Practitioners"), services.accounts.practitioners().stream()
                .map(User::name)).toArray(String[]::new);
    }

    /**
     * Loads the live pool.
     *
     * @param specialty    specialty choice
     * @param practitioner practitioner choice
     * @param dateText     optional day, blank for every upcoming day
     * @return rows {code, when, practitioner, specialty, fee, status, action}
     */
    public TableData load(String specialty, String practitioner, String dateText) {
        LocalDate date = dateText == null || dateText.isBlank() ? null : Formats.date(dateText, "Date");
        Long pid = "All Practitioners".equals(practitioner) ? null : services.accounts.practitioners().stream()
                .filter(p -> p.name().equals(practitioner)).map(User::id).findFirst().orElse(null);
        current = services.booking.openSlots("All Specialties".equals(specialty) ? null : specialty, pid, date);
        Object[][] rows = current.stream().map(v -> new Object[] {v.slot().code(), Formats.whenLong(v.slot()),
            v.practitioner().name(), v.practitioner().specialty(), Formats.money(v.slot().fee()), "Open",
            "Book Slot"}).toArray(Object[][]::new);
        return new TableData(rows, current.stream().mapToLong(v -> v.slot().id()).toArray());
    }

    /** @return the clinic's patients as drop-down labels */
    public String[] patientLabels() {
        patients = services.patients.list(user);
        return patients.stream().map(p -> p.name() + " (PT-" + (3000 + p.id()) + ")").toArray(String[]::new);
    }

    /**
     * Books a slot, recording payment in the same step.
     *
     * @param slotId       slot key
     * @param patientIndex index into {@link #patientLabels()}
     * @param method       Card, Insurance or Cash
     * @param a            first payment field (card number, insurance id or cash received)
     * @param b            second payment field (expiry or covered percentage)
     * @return confirmation text
     */
    public String book(long slotId, int patientIndex, String method, String a, String b) {
        if (patientIndex < 0 || patientIndex >= patients.size()) {
            throw new BusinessRuleException("Register or choose a patient first.");
        }
        PaymentMethod pm = switch (method) {
            case "Card" -> new CardPayment(a, Formats.expiry(b), YearMonth.now(services.clock));
            case "Insurance" -> new InsurancePayment(a, Formats.integer(b, "Covered share"));
            default -> new CashPayment(Formats.decimal(a, "Cash received"));
        };
        AppointmentView v = services.booking.book(user, slotId, patients.get(patientIndex).id(), pm);
        BigDecimal share = pm.patientShare(v.slot().fee());
        return v.appointment().code() + " booked for " + v.patient().name() + ". Patient pays "
                + Formats.money(share) + ".";
    }

    /**
     * Demo helper: another clinic books the first open slot so the conflict message can be seen.
     *
     * @return message describing the booking
     */
    public String simulateConflict() {
        if (current.isEmpty()) {
            throw new BusinessRuleException("There are no open slots to book.");
        }
        User other = services.repositories.users().findByRole(Role.RECEPTIONIST).stream()
                .filter(u -> u.active() && u.enterpriseId() != user.enterpriseId()).findFirst().orElseThrow();
        Patient p = services.repositories.patients().findByClinic(other.enterpriseId()).get(0);
        SlotView first = current.get(0);
        services.booking.book(other, first.slot().id(), p.id(), new CashPayment(first.slot().fee()));
        String clinic = services.repositories.enterprises().findById(other.enterpriseId()).orElseThrow().name();
        return "Slot #" + first.slot().code() + " (" + first.practitioner().name() + " • "
                + Formats.times(first.slot()) + ") was confirmed by " + clinic + " moments ago. "
                + "Please select another open time.";
    }
}
