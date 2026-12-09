package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.ReportService;
import com.mycompany.lab_10.service.ReportService.ClinicRow;
import com.mycompany.lab_10.service.ReportService.PractitionerRow;
import com.mycompany.lab_10.service.Services;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * Agency utilisation report screen.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ReportsController {

    /** Result of one report run. */
    public record Result(String published, String utilisation, String noShowRate, String revenue,
            String publishedNote, String noShowNote, TableData practitioners, TableData clinics, String csv) { }

    private final Services services;
    private final User user;

    /**
     * @param services services
     * @param user     signed-in Agency Admin
     */
    public ReportsController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return Monday of this week as text, the default start date */
    public String defaultFrom() {
        return LocalDate.now(services.clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();
    }

    /** @return Sunday of this week as text, the default end date */
    public String defaultTo() {
        return LocalDate.parse(defaultFrom()).plusDays(6).toString();
    }

    /** @return clinic filter choices, "All Clinics" first */
    public String[] clinicChoices() {
        return java.util.stream.Stream.concat(java.util.stream.Stream.of("All Clinics"),
                services.accounts.clinics().stream().map(c -> c.name())).toArray(String[]::new);
    }

    /**
     * Runs the report.
     *
     * @param fromText   first day
     * @param toText     last day
     * @param clinicName clinic filter, "All Clinics" for none
     * @return figures and tables
     */
    public Result run(String fromText, String toText, String clinicName) {
        LocalDate from = Formats.date(fromText, "From");
        LocalDate to = Formats.date(toText, "To");
        List<PractitionerRow> p = services.reports.practitionerUtilisation(user, from, to);
        List<ClinicRow> c = services.reports.clinicSummary(user, from, to).stream()
                .filter(r -> "All Clinics".equals(clinicName) || r.clinic().name().equals(clinicName)).toList();
        int pub = p.stream().mapToInt(PractitionerRow::published).sum();
        int booked = p.stream().mapToInt(PractitionerRow::booked).sum();
        int noShow = p.stream().mapToInt(PractitionerRow::noShow).sum();
        BigDecimal revenue = c.stream().map(ClinicRow::revenue).reduce(BigDecimal.ZERO, BigDecimal::add);
        Object[][] rows = c.stream().map(r -> new Object[] {r.clinic().name(), r.bookings(), r.completed(), r.lost(),
            Formats.money(r.revenue())}).toArray(Object[][]::new);
        return new Result(String.valueOf(pub), Formats.percent(pub == 0 ? 0 : booked * 100.0 / pub),
                Formats.percent(booked == 0 ? 0 : noShow * 100.0 / booked), Formats.money(revenue),
                "Across " + p.size() + " practitioners", noShow + " of " + booked + " bookings",
                practitionerTable(p), new TableData(rows, c.stream().mapToLong(r -> r.clinic().id()).toArray()),
                practitionerCsv(p));
    }

    static TableData practitionerTable(List<PractitionerRow> rows) {
        Object[][] data = rows.stream().map(r -> new Object[] {r.practitioner().name(), r.practitioner().specialty(),
            r.published(), r.booked(), r.completed(), r.noShow(), Formats.percent(r.utilisation())})
                .toArray(Object[][]::new);
        return new TableData(data, rows.stream().mapToLong(r -> r.practitioner().id()).toArray());
    }

    static String practitionerCsv(List<PractitionerRow> rows) {
        return ReportService.toCsv(new String[] {"Practitioner", "Specialty", "Published", "Booked", "Completed",
            "No-Show", "Utilisation"}, rows.stream().map(r -> new String[] {r.practitioner().name(),
                r.practitioner().specialty(), String.valueOf(r.published()), String.valueOf(r.booked()),
                String.valueOf(r.completed()), String.valueOf(r.noShow()), Formats.percent(r.utilisation())})
                .toList());
    }
}
