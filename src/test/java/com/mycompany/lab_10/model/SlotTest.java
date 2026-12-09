package com.mycompany.lab_10.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Slot}, {@link Appointment} and {@link Notification} helpers.
 *
 * @author syedahmed
 * @version 1.0
 */
class SlotTest {

    private static final LocalDateTime NINE = LocalDateTime.of(2026, 3, 3, 9, 0);

    private final Slot slot = new Slot(7, 1, NINE, NINE.plusMinutes(30), BigDecimal.TEN, SlotStatus.OPEN);

    @Test
    void overlapDetectsSharedTime() {
        assertTrue(slot.overlaps(NINE.plusMinutes(15), NINE.plusMinutes(45)));
        assertTrue(slot.overlaps(NINE.minusMinutes(15), NINE.plusMinutes(5)));
        assertTrue(slot.overlaps(NINE.minusHours(1), NINE.plusHours(1)));
    }

    @Test
    void backToBackSlotsDoNotOverlap() {
        assertFalse(slot.overlaps(NINE.plusMinutes(30), NINE.plusMinutes(60)));
        assertFalse(slot.overlaps(NINE.minusMinutes(30), NINE));
    }

    @Test
    void codesAreReadable() {
        assertEquals("CL-4007", slot.code());
        Appointment a = new Appointment(12, 7, 1, 2, AppointmentStatus.BOOKED, "", NINE);
        assertEquals("APT-2026-8812", a.code());
    }

    @Test
    void statusChangeKeepsEverythingElse() {
        Slot booked = slot.withStatus(SlotStatus.BOOKED);
        assertEquals(SlotStatus.BOOKED, booked.status());
        assertEquals(slot.start(), booked.start());
        assertEquals(SlotStatus.OPEN, slot.status());
    }

    @Test
    void notificationAudienceRules() {
        User receptionist = new User(5, "R", "r@x.org", "h", Role.RECEPTIONIST, 2, true, null);
        User admin = new User(6, "A", "a@x.org", "h", Role.CLINIC_ADMIN, 2, true, null);
        LocalDateTime t = NINE;
        Notification personal = new Notification(1, 5, 0, null, "t", "m", false, t, false);
        Notification roleOnly = new Notification(2, 0, 2, Role.CLINIC_ADMIN, "t", "m", false, t, false);
        Notification wholeClinic = new Notification(3, 0, 2, null, "t", "m", false, t, false);
        Notification elsewhere = new Notification(4, 0, 3, null, "t", "m", false, t, false);
        assertTrue(personal.isFor(receptionist));
        assertFalse(personal.isFor(admin));
        assertFalse(roleOnly.isFor(receptionist));
        assertTrue(roleOnly.isFor(admin));
        assertTrue(wholeClinic.isFor(receptionist) && wholeClinic.isFor(admin));
        assertFalse(elsewhere.isFor(admin));
    }
}
