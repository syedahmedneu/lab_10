package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.Leave;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.service.Views.LeaveImpact;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * Weekly schedule builder: shows a practitioner's week and creates slots, leave and publishes.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ScheduleController {

    /** One tile in the grid. */
    public record Tile(String time, String status, String where, boolean leave) { }

    /** One weekday column. */
    public record Day(String heading, List<Tile> tiles) { }

    private final Services services;
    private final User user;
    private final List<User> practitioners;

    /**
     * @param services services
     * @param user     signed-in Agency Admin
     */
    public ScheduleController(Services services, User user) {
        this.services = services;
        this.user = user;
        this.practitioners = services.schedule.practitioners();
    }

    /** @return drop-down labels such as "Dr. Aisha Patel (General Practice)" */
    public String[] practitionerLabels() {
        return practitioners.stream().map(p -> p.name() + " (" + p.specialty() + ")").toArray(String[]::new);
    }

    /** @return Monday of this week as text */
    public String defaultWeek() {
        return LocalDate.now(services.clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();
    }

    private static LocalDate monday(LocalDate d) {
        return d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * @param practitionerIndex selected practitioner
     * @param weekText          any date in the week
     * @return Monday to Friday columns
     */
    public List<Day> week(int practitionerIndex, String weekText) {
        User p = practitioners.get(practitionerIndex);
        LocalDate monday = monday(Formats.date(weekText, "Week"));
        List<Slot> slots = services.schedule.week(p.id(), monday);
        List<Leave> leaves = services.schedule.leaves(p.id());
        List<Day> out = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            LocalDate d = monday.plusDays(i);
            List<Tile> tiles = new ArrayList<>();
            leaves.stream().filter(l -> !d.isBefore(l.from()) && !d.isAfter(l.to())).findFirst().ifPresent(
                    l -> tiles.add(new Tile(l.reason(), "Leave", "All day • Blocked", true)));
            for (Slot s : slots) {
                if (s.start().toLocalDate().equals(d)) {
                    String status = switch (s.status()) {
                        case DRAFT -> "Draft";
                        case BOOKED -> "Booked";
                        default -> "Open";
                    };
                    String where = switch (s.status()) {
                        case BOOKED -> services.schedule.bookedBy(s.id()).orElse("Booked");
                        case DRAFT -> "Not published";
                        default -> "Shared Live";
                    };
                    tiles.add(new Tile(s.start().toLocalTime() + "-" + s.end().toLocalTime(), status, where, false));
                }
            }
            out.add(new Day(Formats.day(d).replaceFirst(" ", " • "), tiles));
        }
        return out;
    }

    /**
     * Creates draft slots.
     *
     * @param practitionerIndex practitioner
     * @param date              day text
     * @param from              first start text
     * @param to                end text
     * @param minutes           slot length text
     * @param fee               fee text
     * @return number of slots created
     */
    public int createSlots(int practitionerIndex, String date, String from, String to, String minutes, String fee) {
        return services.schedule.createSlots(user, practitioners.get(practitionerIndex).id(),
                Formats.date(date, "Date"), Formats.time(from, "From"), Formats.time(to, "To"),
                Formats.integer(minutes, "Slot length"), Formats.decimal(fee, "Fee")).size();
    }

    /**
     * Publishes the week's drafts.
     *
     * @param practitionerIndex practitioner
     * @param weekText          any date in the week
     * @return number of slots published
     */
    public int publish(int practitionerIndex, String weekText) {
        return services.schedule.publishWeek(user, practitioners.get(practitionerIndex).id(),
                monday(Formats.date(weekText, "Week")));
    }

    /**
     * Records leave and returns the affected appointments with suggested slots.
     *
     * @param practitionerIndex practitioner
     * @param from              first day text
     * @param to                last day text
     * @param reason            reason
     * @return rows {appointment, patient, clinic, original, suggestion}
     */
    public TableData addLeave(int practitionerIndex, String from, String to, String reason) {
        List<LeaveImpact> impacts = services.schedule.addLeave(user, practitioners.get(practitionerIndex).id(),
                Formats.date(from, "From"), Formats.date(to, "To"), reason);
        Object[][] rows = impacts.stream().map(i -> new Object[] {i.appointment().code(), i.patient().name(),
            i.clinic().name(), Formats.whenLong(i.original()), i.suggestion() == null ? "No open slot found"
            : Formats.whenLong(i.suggestion()) + " (" + i.suggestion().code() + ")"}).toArray(Object[][]::new);
        return new TableData(rows, impacts.stream().mapToLong(i -> i.appointment().id()).toArray());
    }
}
