package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.PaymentKind;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.ReportService.ClinicRow;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.service.Views.AppointmentView;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Clinic dashboard and report figures for a Clinic Admin, for the current week.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ClinicReportsController {

    /** Weekly figures. */
    public record Summary(String bookings, String completed, String completedNote, String lost, String lostNote,
            String revenue, String todayBookings) { }

    private final Services services;
    private final User user;
    private final LocalDate monday;

    /**
     * @param services services
     * @param user     signed-in Clinic Admin
     */
    public ClinicReportsController(Services services, User user) {
        this.services = services;
        this.user = user;
        this.monday = LocalDate.now(services.clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** @return label for the week */
    public String weekLabel() {
        return "Week of " + Formats.shortDay(monday) + " – " + Formats.shortDay(monday.plusDays(6));
    }

    /** @return this week's totals for the clinic */
    public Summary summary() {
        ClinicRow r = services.reports.clinicSummary(user, monday, monday.plusDays(6)).get(0);
        LocalDate today = LocalDate.now(services.clock);
        long todayCount = services.booking.clinicAppointments(user).stream()
                .filter(v -> v.slot().start().toLocalDate().equals(today)
                        && v.appointment().status() != AppointmentStatus.CANCELLED).count();
        double pc = r.bookings() == 0 ? 0 : r.completed() * 100.0 / r.bookings();
        double pl = r.bookings() == 0 ? 0 : r.lost() * 100.0 / r.bookings();
        return new Summary(String.valueOf(r.bookings()), String.valueOf(r.completed()),
                Formats.percent(pc) + " of bookings", String.valueOf(r.lost()), Formats.percent(pl) + " of bookings",
                Formats.money(r.revenue()), String.valueOf(todayCount));
    }

    /** @return rows {practitioner, specialty, bookings, completed, cancelled/no-show, revenue} */
    public TableData byPractitioner() {
        List<AppointmentView> list = services.booking.clinicAppointments(user).stream()
                .filter(v -> !v.slot().start().toLocalDate().isBefore(monday)
                        && !v.slot().start().toLocalDate().isAfter(monday.plusDays(6))).toList();
        Map<User, List<AppointmentView>> by = new LinkedHashMap<>();
        list.forEach(v -> by.computeIfAbsent(v.practitioner(), k -> new java.util.ArrayList<>()).add(v));
        Object[][] rows = by.entrySet().stream().map(e -> {
            List<AppointmentView> l = e.getValue();
            long active = l.stream().filter(v -> v.appointment().status() != AppointmentStatus.CANCELLED).count();
            long done = l.stream().filter(v -> v.appointment().status() == AppointmentStatus.COMPLETED).count();
            BigDecimal revenue = l.stream().filter(v -> v.appointment().status() != AppointmentStatus.CANCELLED)
                    .map(v -> v.payment().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
            long noShow = l.stream().filter(v -> v.appointment().status() == AppointmentStatus.NO_SHOW).count();
            return new Object[] {e.getKey().name(), e.getKey().specialty(), active, done,
                (l.size() - active) + noShow, Formats.money(revenue)};
        }).toArray(Object[][]::new);
        return new TableData(rows, by.keySet().stream().mapToLong(User::id).toArray());
    }

    /** @return revenue per payment method as {label, amount text, share} */
    public List<Object[]> revenueByMethod() {
        Map<PaymentKind, BigDecimal> m = services.reports.revenueByMethod(user, monday, monday.plusDays(6));
        BigDecimal total = m.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return m.entrySet().stream().map(e -> new Object[] {e.getKey().label(), Formats.money(e.getValue()),
            total.signum() == 0 ? 0.0 : e.getValue().doubleValue() / total.doubleValue()}).toList();
    }

    /** @return CSV of the by-practitioner table */
    public String csv() {
        TableData t = byPractitioner();
        return com.mycompany.lab_10.service.ReportService.toCsv(new String[] {"Practitioner", "Specialty",
            "Bookings", "Completed", "Cancelled/No-Show", "Revenue"},
                java.util.Arrays.stream(t.rows()).map(r -> java.util.Arrays.stream(r).map(String::valueOf)
                        .toArray(String[]::new)).toList());
    }
}
