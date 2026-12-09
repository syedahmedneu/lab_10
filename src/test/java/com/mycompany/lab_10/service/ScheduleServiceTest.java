package com.mycompany.lab_10.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.CashPayment;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.service.Views.LeaveImpact;
import com.mycompany.lab_10.support.World;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests for slot creation, publishing and leave handling in {@link ScheduleService}.
 *
 * @author syedahmed
 * @version 1.0
 */
class ScheduleServiceTest {

    /** A Tuesday three weeks after the frozen clock, beyond the demo slots. */
    private static final LocalDate DAY = LocalDate.of(2026, 3, 24);
    private static final LocalDate WEEK = LocalDate.of(2026, 3, 23);

    private final World w = new World();
    private final ScheduleService schedule = w.services.schedule;

    private List<Slot> create(int fromHour, int toHour) {
        return schedule.createSlots(w.agencyAdmin, w.practitioner.id(), DAY, LocalTime.of(fromHour, 0),
                LocalTime.of(toHour, 0), 30, BigDecimal.TEN);
    }

    @Test
    void rangeIsCutIntoDraftSlots() {
        List<Slot> made = create(9, 11);
        assertEquals(4, made.size());
        assertTrue(made.stream().allMatch(s -> s.status() == SlotStatus.DRAFT));
        assertEquals(LocalTime.of(9, 30), made.get(1).start().toLocalTime());
    }

    @Test
    void overlappingSlotsAreRejected() {
        create(9, 11);
        assertThrows(BusinessRuleException.class, () -> create(10, 12));
    }

    @Test
    void adjacentRangesAreAllowed() {
        create(9, 11);
        assertEquals(4, create(11, 13).size());
    }

    @Test
    void invalidRangesAreRejected() {
        assertThrows(BusinessRuleException.class, () -> create(11, 9));
        assertThrows(BusinessRuleException.class, () -> schedule.createSlots(w.agencyAdmin, w.practitioner.id(), DAY,
                LocalTime.of(9, 0), LocalTime.of(9, 20), 30, BigDecimal.TEN));
        assertThrows(BusinessRuleException.class, () -> schedule.createSlots(w.agencyAdmin, w.practitioner.id(), DAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 30, BigDecimal.ZERO));
    }

    @Test
    void slotsCannotBeCreatedInThePast() {
        assertThrows(BusinessRuleException.class, () -> schedule.createSlots(w.agencyAdmin, w.practitioner.id(),
                LocalDate.of(2026, 3, 2), LocalTime.of(6, 0), LocalTime.of(7, 0), 30, BigDecimal.TEN));
    }

    @Test
    void onlyAgencyAdminCreatesSlots() {
        assertThrows(BusinessRuleException.class, () -> schedule.createSlots(w.riversideReceptionist,
                w.practitioner.id(), DAY, LocalTime.of(9, 0), LocalTime.of(10, 0), 30, BigDecimal.TEN));
        assertThrows(BusinessRuleException.class, () -> schedule.createSlots(w.practitioner,
                w.practitioner.id(), DAY, LocalTime.of(9, 0), LocalTime.of(10, 0), 30, BigDecimal.TEN));
    }

    @Test
    void draftSlotsAreInvisibleToClinicsUntilPublished() {
        create(9, 10);
        assertTrue(w.services.booking.openSlots(null, w.practitioner.id(), DAY).isEmpty());
        assertEquals(2, schedule.publishWeek(w.agencyAdmin, w.practitioner.id(), WEEK));
        assertEquals(2, w.services.booking.openSlots(null, w.practitioner.id(), DAY).size());
    }

    @Test
    void leaveBlocksNewSlots() {
        schedule.addLeave(w.agencyAdmin, w.practitioner.id(), DAY, DAY, "Conference");
        assertTrue(schedule.onLeave(w.practitioner.id(), DAY));
        assertFalse(schedule.onLeave(w.practitioner.id(), DAY.plusDays(1)));
        assertThrows(BusinessRuleException.class, () -> create(9, 10));
    }

    @Test
    void leaveWithdrawsBookingsNotifiesClinicAndSuggestsReplacement() {
        create(9, 11);
        schedule.publishWeek(w.agencyAdmin, w.practitioner.id(), WEEK);
        Slot booked = w.services.booking.openSlots(null, w.practitioner.id(), DAY).get(0).slot();
        long patient = w.services.patients.list(w.northgateReceptionist).get(0).id();
        var appt = w.services.booking.book(w.northgateReceptionist, booked.id(), patient,
                new CashPayment(booked.fee()));

        List<LeaveImpact> impact = schedule.addLeave(w.agencyAdmin, w.practitioner.id(), DAY, DAY, "Sick leave");

        assertEquals(1, impact.size());
        assertEquals(appt.appointment().id(), impact.get(0).appointment().id());
        assertNotNull(impact.get(0).suggestion());
        assertEquals(AppointmentStatus.CANCELLED,
                w.repos.appointments().findById(appt.appointment().id()).orElseThrow().status());
        assertEquals(SlotStatus.WITHDRAWN, w.repos.slots().findById(booked.id()).orElseThrow().status());
        assertTrue(w.services.notifications.unread(w.northgateReceptionist).stream()
                .anyMatch(n -> n.title().equals("Appointment withdrawn")));
        assertTrue(w.services.booking.openSlots(null, w.practitioner.id(), DAY).isEmpty());
    }

    @Test
    void leaveWithNothingBookedAffectsNobody() {
        assertTrue(schedule.addLeave(w.agencyAdmin, w.practitioner.id(), DAY, DAY, "Holiday").isEmpty());
    }

    @Test
    void leaveEndingBeforeItStartsIsRejected() {
        assertThrows(BusinessRuleException.class,
                () -> schedule.addLeave(w.agencyAdmin, w.practitioner.id(), DAY, DAY.minusDays(1), "x"));
    }
}
