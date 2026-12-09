package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * Practitioner roster and partner clinic list for the agency.
 *
 * @author syedahmed
 * @version 1.0
 */
public class RosterController {

    private final Services services;
    private final User user;

    /**
     * @param services services
     * @param user     signed-in Agency Admin
     */
    public RosterController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return specialties offered in the agency, for the onboarding drop-down */
    public String[] specialties() {
        return new String[] {"General Practice", "Physiotherapy", "Sports Medicine"};
    }

    /** @return practitioner rows {name, specialty, email, slots this week, status} */
    public TableData practitioners() {
        LocalDate mon = LocalDate.now(services.clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<User> list = services.accounts.practitioners();
        Object[][] rows = list.stream().map(p -> new Object[] {p.name(), p.specialty(), p.email(),
            services.schedule.week(p.id(), mon).size(),
            services.schedule.onLeave(p.id(), LocalDate.now(services.clock)) ? "On Leave"
            : p.active() ? "Active" : "Inactive"}).toArray(Object[][]::new);
        return new TableData(rows, list.stream().mapToLong(User::id).toArray());
    }

    /** @return clinic rows {name, address, admin contact, bookings this week, status} */
    public TableData clinics() {
        LocalDate mon = LocalDate.now(services.clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var list = services.accounts.clinics();
        Object[][] rows = list.stream().map(c -> {
            long bookings = services.reports.clinicSummary(user, mon, mon.plusDays(6)).stream()
                    .filter(r -> r.clinic().id() == c.id()).mapToInt(r -> r.bookings()).sum();
            String admin = services.repositories.users().findByEnterprise(c.id()).stream()
                    .filter(u -> u.role() == com.mycompany.lab_10.model.Role.CLINIC_ADMIN).map(User::email)
                    .findFirst().orElse("");
            return new Object[] {c.name(), c.address(), admin, bookings, "Active"};
        }).toArray(Object[][]::new);
        return new TableData(rows, list.stream().mapToLong(c -> c.id()).toArray());
    }

    /** Onboards a practitioner. */
    public void onboardPractitioner(String name, String specialty, String email, String password) {
        services.accounts.onboardPractitioner(user, name, specialty, email, password);
    }

    /** Onboards a clinic and its Clinic Admin. */
    public void onboardClinic(String name, String address, String adminName, String adminEmail, String password) {
        services.accounts.onboardClinic(user, name, address, adminName, adminEmail, password);
    }
}
