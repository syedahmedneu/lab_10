package com.mycompany.lab_10.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.CardPayment;
import com.mycompany.lab_10.model.CashPayment;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.PaymentKind;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.service.Views.AppointmentView;
import com.mycompany.lab_10.support.World;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/**
 * Tests for booking, cancelling, rescheduling and recording outcomes in {@link BookingService}.
 *
 * @author syedahmed
 * @version 1.0
 */
class BookingServiceTest {

    private final World w = new World();
    private final BookingService booking = w.services.booking;
    private final Patient riversidePatient = w.services.patients.list(w.riversideReceptionist).get(0);
    private final Patient northgatePatient = w.services.patients.list(w.northgateReceptionist).get(0);

    private AppointmentView bookCash(Slot slot) {
        return booking.book(w.riversideReceptionist, slot.id(), riversidePatient.id(), new CashPayment(slot.fee()));
    }

    private SlotStatus slotStatus(long id) {
        return w.repos.slots().findById(id).orElseThrow().status();
    }

    @Test
    void bookingStoresAppointmentPaymentAndMarksSlotBooked() {
        Slot slot = w.farSlot();
        AppointmentView v = bookCash(slot);
        assertEquals(AppointmentStatus.BOOKED, v.appointment().status());
        assertEquals(w.riversideReceptionist.enterpriseId(), v.appointment().clinicId());
        assertNotNull(v.payment());
        assertEquals(PaymentKind.CASH, v.payment().kind());
        assertEquals(0, slot.fee().compareTo(v.payment().amount()));
        assertEquals(SlotStatus.BOOKED, slotStatus(slot.id()));
    }

    @Test
    void bookedSlotLeavesTheOpenPool() {
        Slot slot = w.farSlot();
        bookCash(slot);
        assertTrue(booking.openSlots(null, null, null).stream().noneMatch(v -> v.slot().id() == slot.id()));
    }

    @Test
    void secondClinicCannotTakeTheSameSlot() {
        Slot slot = w.farSlot();
        bookCash(slot);
        assertThrows(SlotTakenException.class, () -> booking.book(w.northgateReceptionist, slot.id(),
                northgatePatient.id(), new CashPayment(slot.fee())));
    }

    @Test
    void failedPaymentLeavesNothingBehind() {
        Slot slot = w.farSlot();
        int before = w.repos.appointments().findAll().size();
        assertThrows(BusinessRuleException.class, () -> booking.book(w.riversideReceptionist, slot.id(),
                riversidePatient.id(), new CardPayment("1234", YearMonth.of(2030, 1), YearMonth.of(2026, 3))));
        assertThrows(BusinessRuleException.class, () -> booking.book(w.riversideReceptionist, slot.id(),
                riversidePatient.id(), new CashPayment(java.math.BigDecimal.ONE)));
        assertEquals(before, w.repos.appointments().findAll().size());
        assertEquals(SlotStatus.OPEN, slotStatus(slot.id()));
    }

    @Test
    void clinicCanOnlyBookItsOwnPatients() {
        Slot slot = w.farSlot();
        assertThrows(BusinessRuleException.class, () -> booking.book(w.riversideReceptionist, slot.id(),
                northgatePatient.id(), new CashPayment(slot.fee())));
    }

    @Test
    void onlyReceptionistsBook() {
        Slot slot = w.farSlot();
        assertThrows(BusinessRuleException.class, () -> booking.book(w.riversideAdmin, slot.id(),
                riversidePatient.id(), new CashPayment(slot.fee())));
    }

    @Test
    void slotThatAlreadyStartedCannotBeBooked() {
        Slot past = w.repos.slots().findByStatus(SlotStatus.OPEN).stream()
                .filter(s -> s.start().isBefore(w.now())).findFirst().orElse(null);
        if (past == null) {
            // the frozen clock is early on Monday, so create one explicitly
            past = w.repos.slots().insert(new Slot(0, w.practitioner.id(), w.now().minusHours(2),
                    w.now().minusHours(1), java.math.BigDecimal.TEN, SlotStatus.OPEN));
        }
        Slot slot = past;
        assertThrows(SlotTakenException.class, () -> bookCash(slot));
    }

    @Test
    void manyClinicsRacingForOneSlotProduceExactlyOneBooking() throws InterruptedException {
        Slot slot = w.farSlot();
        int threads = 8;
        AtomicInteger wins = new AtomicInteger();
        AtomicInteger lost = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> all = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            boolean riverside = i % 2 == 0;
            Thread t = new Thread(() -> {
                try {
                    start.await();
                    booking.book(riverside ? w.riversideReceptionist : w.northgateReceptionist, slot.id(),
                            (riverside ? riversidePatient : northgatePatient).id(), new CashPayment(slot.fee()));
                    wins.incrementAndGet();
                } catch (SlotTakenException e) {
                    lost.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            all.add(t);
            t.start();
        }
        start.countDown();
        for (Thread t : all) {
            t.join();
        }
        assertEquals(1, wins.get());
        assertEquals(threads - 1, lost.get());
        assertTrue(w.repos.appointments().findActiveBySlot(slot.id()).isPresent());
    }

    @Test
    void cancellingWithEnoughNoticeReopensTheSlot() {
        Slot slot = w.farSlot();
        AppointmentView v = bookCash(slot);
        booking.cancel(w.riversideReceptionist, v.appointment().id());
        assertEquals(AppointmentStatus.CANCELLED,
                w.repos.appointments().findById(v.appointment().id()).orElseThrow().status());
        assertEquals(SlotStatus.OPEN, slotStatus(slot.id()));
        assertFalse(w.repos.appointments().findActiveBySlot(slot.id()).isPresent());
        assertEquals(AppointmentStatus.BOOKED, bookCash(slot).appointment().status());
    }

    @Test
    void cancellingTwiceIsRefused() {
        AppointmentView v = bookCash(w.farSlot());
        booking.cancel(w.riversideReceptionist, v.appointment().id());
        assertThrows(BusinessRuleException.class, () -> booking.cancel(w.riversideReceptionist, v.appointment().id()));
    }

    @Test
    void cancellingInsideTheNoticePeriodIsRefused() {
        Slot near = w.nearSlot();
        AppointmentView v = bookCash(near);
        assertThrows(BusinessRuleException.class, () -> booking.cancel(w.riversideReceptionist, v.appointment().id()));
        assertEquals(SlotStatus.BOOKED, slotStatus(near.id()));
    }

    @Test
    void anotherClinicCannotCancel() {
        AppointmentView v = bookCash(w.farSlot());
        assertThrows(BusinessRuleException.class, () -> booking.cancel(w.northgateReceptionist, v.appointment().id()));
    }

    @Test
    void reschedulingMovesTheBookingAndSwapsSlotStates() {
        Slot from = w.openSlotsAtLeast(30).get(0);
        Slot to = w.openSlotsAtLeast(30).get(5);
        AppointmentView v = bookCash(from);
        booking.reschedule(w.riversideReceptionist, v.appointment().id(), to.id());
        assertEquals(to.id(), w.repos.appointments().findById(v.appointment().id()).orElseThrow().slotId());
        assertEquals(SlotStatus.OPEN, slotStatus(from.id()));
        assertEquals(SlotStatus.BOOKED, slotStatus(to.id()));
        assertTrue(w.repos.payments().findByAppointment(v.appointment().id()).isPresent());
    }

    @Test
    void reschedulingInsideTheNoticePeriodIsRefused() {
        AppointmentView v = bookCash(w.nearSlot());
        Slot target = w.farSlot();
        assertThrows(BusinessRuleException.class,
                () -> booking.reschedule(w.riversideReceptionist, v.appointment().id(), target.id()));
        assertEquals(SlotStatus.OPEN, slotStatus(target.id()));
    }

    @Test
    void reschedulingToATakenSlotIsRefused() {
        List<Slot> open = w.openSlotsAtLeast(30);
        AppointmentView mine = bookCash(open.get(0));
        booking.book(w.northgateReceptionist, open.get(1).id(), northgatePatient.id(),
                new CashPayment(open.get(1).fee()));
        assertThrows(BusinessRuleException.class,
                () -> booking.reschedule(w.riversideReceptionist, mine.appointment().id(), open.get(1).id()));
    }

    @Test
    void clinicsOnlySeeTheirOwnAppointments() {
        long riverside = w.riversideReceptionist.enterpriseId();
        assertFalse(booking.clinicAppointments(w.riversideReceptionist).isEmpty());
        assertTrue(booking.clinicAppointments(w.riversideReceptionist).stream()
                .allMatch(v -> v.appointment().clinicId() == riverside));
        assertTrue(booking.clinicAppointments(w.northgateAdmin).stream()
                .allMatch(v -> v.appointment().clinicId() == w.northgateAdmin.enterpriseId()));
    }

    @Test
    void practitionerSeesOnlyOwnAppointmentsAndOnlyOwnerRecordsOutcome() {
        var mine = booking.practitionerAppointments(w.practitioner, null);
        assertFalse(mine.isEmpty());
        assertTrue(mine.stream().allMatch(v -> v.slot().practitionerId() == w.practitioner.id()));
        AppointmentView pending = mine.stream()
                .filter(v -> v.appointment().status() == AppointmentStatus.BOOKED).findFirst().orElseThrow();
        long id = pending.appointment().id();

        assertThrows(BusinessRuleException.class,
                () -> booking.recordOutcome(w.otherPractitioner, id, AppointmentStatus.COMPLETED, ""));
        booking.recordOutcome(w.practitioner, id, AppointmentStatus.COMPLETED, "Went well");
        var saved = w.repos.appointments().findById(id).orElseThrow();
        assertEquals(AppointmentStatus.COMPLETED, saved.status());
        assertEquals("Went well", saved.notes());
        assertThrows(BusinessRuleException.class,
                () -> booking.recordOutcome(w.practitioner, id, AppointmentStatus.NO_SHOW, ""));
    }

    @Test
    void outcomeMustBeCompletedOrNoShow() {
        AppointmentView pending = booking.practitionerAppointments(w.practitioner, null).stream()
                .filter(v -> v.appointment().status() == AppointmentStatus.BOOKED).findFirst().orElseThrow();
        assertThrows(BusinessRuleException.class, () -> booking.recordOutcome(w.practitioner,
                pending.appointment().id(), AppointmentStatus.BOOKED, ""));
    }

    @Test
    void openSlotFiltersNarrowTheResults() {
        var gp = booking.openSlots("General Practice", null, null);
        assertFalse(gp.isEmpty());
        assertTrue(gp.stream().allMatch(v -> "General Practice".equals(v.practitioner().specialty())));
        var one = booking.openSlots(null, w.otherPractitioner.id(), null);
        assertTrue(one.stream().allMatch(v -> v.slot().practitionerId() == w.otherPractitioner.id()));
    }
}
