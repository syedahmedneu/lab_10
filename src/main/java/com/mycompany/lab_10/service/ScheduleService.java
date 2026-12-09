package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.Leave;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Views.LeaveImpact;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Agency schedule rules: creating, publishing and withdrawing slots and recording leave.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ScheduleService {

    private final Repositories repos;
    private final Clock clock;
    private final NotificationService notifications;

    /**
     * @param repos         data access
     * @param clock         time source
     * @param notifications notification sender
     */
    public ScheduleService(Repositories repos, Clock clock, NotificationService notifications) {
        this.repos = repos;
        this.clock = clock;
        this.notifications = notifications;
    }

    private void requireAdmin(User actor) {
        if (actor == null || actor.role() != Role.AGENCY_ADMIN) {
            throw new BusinessRuleException("Only Agency Admins can change practitioner schedules.");
        }
    }

    private User practitioner(long id) {
        return repos.users().findById(id).filter(u -> u.role() == Role.PRACTITIONER)
                .orElseThrow(() -> new BusinessRuleException("Practitioner not found."));
    }

    /**
     * @param slotId a slot
     * @return the name of the clinic holding the slot, if it is booked
     */
    public java.util.Optional<String> bookedBy(long slotId) {
        return repos.appointments().findActiveBySlot(slotId)
                .flatMap(a -> repos.enterprises().findById(a.clinicId())).map(com.mycompany.lab_10.model.Enterprise::name);
    }

    /** @return every practitioner */
    public List<User> practitioners() {
        return repos.users().findByRole(Role.PRACTITIONER);
    }

    /**
     * Creates draft slots of equal length filling a time range.
     *
     * @param actor          signed-in user, must be an Agency Admin
     * @param practitionerId practitioner
     * @param date           day
     * @param from           first start time
     * @param to             end of the last slot
     * @param minutes        slot length in minutes
     * @param fee            fee per slot
     * @return the created slots
     * @throws BusinessRuleException for bad input, overlap with an existing slot, or leave
     */
    public List<Slot> createSlots(User actor, long practitionerId, LocalDate date, LocalTime from, LocalTime to,
            int minutes, BigDecimal fee) {
        requireAdmin(actor);
        practitioner(practitionerId);
        if (minutes <= 0 || !to.isAfter(from)) {
            throw new BusinessRuleException("The end time must be after the start time.");
        }
        if (Duration.between(from, to).toMinutes() < minutes) {
            throw new BusinessRuleException("The time range is shorter than one slot.");
        }
        if (fee == null || fee.signum() <= 0) {
            throw new BusinessRuleException("Enter a fee greater than zero.");
        }
        if (date.atTime(from).isBefore(LocalDateTime.now(clock))) {
            throw new BusinessRuleException("Slots cannot be created in the past.");
        }
        if (onLeave(practitionerId, date)) {
            throw new BusinessRuleException("The practitioner is on leave on " + date + ".");
        }
        List<Slot> existing = activeSlots(practitionerId, date);
        List<Slot> planned = new ArrayList<>();
        for (LocalDateTime s = date.atTime(from); !s.plusMinutes(minutes).isAfter(date.atTime(to));
                s = s.plusMinutes(minutes)) {
            LocalDateTime e = s.plusMinutes(minutes);
            for (Slot x : existing) {
                if (x.overlaps(s, e)) {
                    throw new BusinessRuleException("Overlaps an existing slot at " + x.start().toLocalTime()
                            + " - " + x.end().toLocalTime() + ".");
                }
            }
            planned.add(new Slot(0, practitionerId, s, e, fee, SlotStatus.DRAFT));
        }
        return repos.unitOfWork().run(() -> planned.stream().map(repos.slots()::insert).toList());
    }

    private List<Slot> activeSlots(long practitionerId, LocalDate date) {
        return repos.slots().findByPractitioner(practitionerId, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream().filter(s -> s.status() != SlotStatus.WITHDRAWN).toList();
    }

    /**
     * @param practitionerId practitioner
     * @param date           day
     * @return true if the day falls inside any of the practitioner's leave
     */
    public boolean onLeave(long practitionerId, LocalDate date) {
        return repos.leaves().findByPractitioner(practitionerId).stream()
                .anyMatch(l -> !date.isBefore(l.from()) && !date.isAfter(l.to()));
    }

    /**
     * @param practitionerId practitioner
     * @param weekStart      Monday of the week
     * @return the week's slots that are not withdrawn, ordered by start
     */
    public List<Slot> week(long practitionerId, LocalDate weekStart) {
        return repos.slots().findByPractitioner(practitionerId, weekStart.atStartOfDay(),
                weekStart.plusDays(7).atStartOfDay()).stream().filter(s -> s.status() != SlotStatus.WITHDRAWN)
                .toList();
    }

    /**
     * @param practitionerId practitioner
     * @return the practitioner's leave
     */
    public List<Leave> leaves(long practitionerId) {
        return repos.leaves().findByPractitioner(practitionerId);
    }

    /**
     * Makes the week's draft slots visible to every clinic.
     *
     * @param actor          signed-in user, must be an Agency Admin
     * @param practitionerId practitioner
     * @param weekStart      Monday of the week
     * @return number of slots published
     */
    public int publishWeek(User actor, long practitionerId, LocalDate weekStart) {
        requireAdmin(actor);
        List<Slot> drafts = week(practitionerId, weekStart).stream().filter(s -> s.status() == SlotStatus.DRAFT)
                .toList();
        if (drafts.isEmpty()) {
            throw new BusinessRuleException("There are no draft slots to publish for this week.");
        }
        repos.unitOfWork().run(() -> {
            drafts.forEach(s -> repos.slots().update(s.withStatus(SlotStatus.OPEN)));
            return null;
        });
        return drafts.size();
    }

    /**
     * Records leave. Slots in the period are withdrawn; booked appointments are cancelled, each clinic is
     * notified and the nearest open slot with the same specialty is suggested.
     *
     * @param actor          signed-in user, must be an Agency Admin
     * @param practitionerId practitioner
     * @param from           first day of leave
     * @param to             last day of leave
     * @param reason         reason text
     * @return the appointments that were affected
     */
    public List<LeaveImpact> addLeave(User actor, long practitionerId, LocalDate from, LocalDate to,
            String reason) {
        requireAdmin(actor);
        User p = practitioner(practitionerId);
        if (to.isBefore(from)) {
            throw new BusinessRuleException("The leave end date is before the start date.");
        }
        if (to.isBefore(LocalDate.now(clock))) {
            throw new BusinessRuleException("Leave cannot be recorded entirely in the past.");
        }
        List<LeaveImpact> impacts = repos.unitOfWork().run(() -> {
            repos.leaves().insert(new Leave(0, practitionerId, from, to, reason));
            List<LeaveImpact> found = new ArrayList<>();
            for (Slot s : repos.slots().findByPractitioner(practitionerId, from.atStartOfDay(),
                    to.plusDays(1).atStartOfDay())) {
                if (s.status() == SlotStatus.WITHDRAWN) {
                    continue;
                }
                if (s.status() == SlotStatus.BOOKED) {
                    Appointment a = repos.appointments().findActiveBySlot(s.id()).orElse(null);
                    if (a != null && a.status() == AppointmentStatus.BOOKED) {
                        repos.appointments().update(a.withStatus(AppointmentStatus.CANCELLED));
                        found.add(new LeaveImpact(a, s, repos.patients().findById(a.patientId()).orElseThrow(),
                                repos.enterprises().findById(a.clinicId()).orElseThrow(), null));
                    }
                }
                repos.slots().update(s.withStatus(SlotStatus.WITHDRAWN));
            }
            return found;
        });
        Set<Long> used = new HashSet<>();
        List<LeaveImpact> result = new ArrayList<>();
        for (LeaveImpact i : impacts) {
            Slot suggestion = nearestOpen(p, i.original(), from, to, used);
            if (suggestion != null) {
                used.add(suggestion.id());
            }
            result.add(new LeaveImpact(i.appointment(), i.original(), i.patient(), i.clinic(), suggestion));
            notifications.toRole(i.clinic().id(), Role.RECEPTIONIST, "Appointment withdrawn",
                    p.name() + " is on leave. " + i.appointment().code() + " for " + i.patient().name()
                            + " needs rebooking" + (suggestion == null ? "." : "; suggested " + suggestion.code()
                            + " at " + suggestion.start().toLocalDate() + " " + suggestion.start().toLocalTime()
                            + "."), true);
        }
        return result;
    }

    /**
     * Finds the open slot with the same specialty nearest in time to a slot.
     *
     * @param practitioner practitioner who is leaving (sets the specialty)
     * @param original     the withdrawn slot
     * @param from         leave start
     * @param to           leave end
     * @param exclude      slot ids already suggested
     * @return the suggestion or {@code null}
     */
    private Slot nearestOpen(User practitioner, Slot original, LocalDate from, LocalDate to, Set<Long> exclude) {
        LocalDateTime now = LocalDateTime.now(clock);
        return repos.slots().findByStatus(SlotStatus.OPEN).stream()
                .filter(s -> s.start().isAfter(now) && !exclude.contains(s.id()))
                .filter(s -> repos.users().findById(s.practitionerId())
                        .map(u -> practitioner.specialty().equals(u.specialty())).orElse(false))
                .min(Comparator.comparingLong(s -> Math.abs(Duration.between(original.start(), s.start())
                        .toMinutes())))
                .orElse(null);
    }
}
