package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.Notification;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.ReportService.ClinicRow;
import com.mycompany.lab_10.service.ReportService.PractitionerRow;
import com.mycompany.lab_10.service.Services;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * Figures for the agency dashboard.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AgencyDashboardController {

    /** Headline figures. */
    public record Stats(String practitioners, String practitionerNote, String openSlots, String bookings,
            String utilisation, String utilisationNote) { }

    /** One clinic's share of bookings. */
    public record ClinicShare(String name, int bookings, double share) { }

    private final Services services;
    private final User user;
    private final LocalDate monday;

    /**
     * @param services services
     * @param user     signed-in Agency Admin
     */
    public AgencyDashboardController(Services services, User user) {
        this.services = services;
        this.user = user;
        this.monday = LocalDate.now(services.clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** @return label for the reporting week */
    public String weekLabel() {
        return Formats.shortDay(monday) + " – " + Formats.shortDay(monday.plusDays(6));
    }

    private double utilisation(LocalDate from) {
        List<PractitionerRow> rows = services.reports.practitionerUtilisation(user, from, from.plusDays(6));
        int pub = rows.stream().mapToInt(PractitionerRow::published).sum();
        int booked = rows.stream().mapToInt(PractitionerRow::booked).sum();
        return pub == 0 ? 0 : booked * 100.0 / pub;
    }

    /** @return the headline figures */
    public Stats stats() {
        List<User> p = services.accounts.practitioners();
        long physios = p.stream().filter(x -> "Physiotherapy".equals(x.specialty())).count();
        int bookings = services.reports.clinicSummary(user, monday, monday.plusDays(6)).stream()
                .mapToInt(ClinicRow::bookings).sum();
        double now = utilisation(monday);
        double diff = now - utilisation(monday.minusDays(7));
        return new Stats(String.valueOf(p.size()), (p.size() - physios) + " Doctors • " + physios
                + " Physiotherapists", String.valueOf(services.booking.openSlots(null, null, null).size()),
                String.valueOf(bookings), Formats.percent(now),
                String.format("%+.1f%% vs prior week", diff));
    }

    /** @return each clinic's bookings this week and its share of the total */
    public List<ClinicShare> clinicShares() {
        List<ClinicRow> rows = services.reports.clinicSummary(user, monday, monday.plusDays(6));
        int total = rows.stream().mapToInt(ClinicRow::bookings).sum();
        return rows.stream().map(r -> new ClinicShare(r.clinic().name(), r.bookings(),
                total == 0 ? 0 : r.bookings() / (double) total)).toList();
    }

    /** @return up to two recent unread notifications as {title, message, urgent} */
    public String[][] alerts() {
        return services.notifications.unread(user).stream().limit(2)
                .map((Notification n) -> new String[] {n.title(), n.message(), String.valueOf(n.urgent())})
                .toArray(String[][]::new);
    }

    /** @return practitioner utilisation rows for the week */
    public TableData utilisation() {
        List<PractitionerRow> rows = services.reports.practitionerUtilisation(user, monday, monday.plusDays(6));
        return ReportsController.practitionerTable(rows);
    }

    /** @return CSV of this week's practitioner utilisation */
    public String csv() {
        return ReportsController.practitionerCsv(services.reports.practitionerUtilisation(user, monday,
                monday.plusDays(6)));
    }
}
