package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.Payment;
import com.mycompany.lab_10.model.PaymentMethod;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Views.AppointmentView;
import com.mycompany.lab_10.service.Views.SlotView;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Booking rules: live open slots, payment-first booking, cancel, reschedule and session outcomes.
 *
 * @author syedahmed
 * @version 1.0
 */
public class BookingService {

    /** Hours before the session after which a clinic can no longer cancel or reschedule. */
    public static final long CANCEL_NOTICE_HOURS = 24;

    private final Repositories repos;
    private final Clock clock;
    private final NotificationService notifications;

    /**
     * @param repos         data access
     * @param clock         time source
     * @param notifications notification sender
     */
    public BookingService(Repositories repos, Clock clock, NotificationService notifications) {
        this.repos = repos;
        this.clock = clock;
        this.notifications = notifications;
    }

    private static void requireRole(User actor, Role role, String what) {
        if (actor == null || actor.role() != role) {
            throw new BusinessRuleException("Only a " + role.label() + " can " + what + ".");
        }
    }

    /**
     * Lists the live pool of open slots visible to every clinic.
     *
     * @param specialty      specialty filter or {@code null}
     * @param practitionerId practitioner filter or {@code null}
     * @param date           day filter or {@code null}
     * @return future open slots ordered by start
     */
    public List<SlotView> openSlots(String specialty, Long practitionerId, LocalDate date) {
        LocalDateTime now = LocalDateTime.now(clock);
        return repos.slots().findByStatus(SlotStatus.OPEN).stream()
                .filter(s -> s.start().isAfter(now))
                .filter(s -> practitionerId == null || s.practitionerId() == practitionerId)
                .filter(s -> date == null || s.start().toLocalDate().equals(date))
                .map(s -> new SlotView(s, repos.users().findById(s.practitionerId()).orElseThrow()))
                .filter(v -> specialty == null || specialty.equals(v.practitioner().specialty()))
                .sorted(Comparator.comparing((SlotView v) -> v.slot().start())).toList();
    }

    /**
     * Books an open slot for one of the clinic's patients. The appointment exists only once the payment is
     * valid and recorded; both are saved in one atomic step.
     *
     * @param actor     signed-in receptionist
     * @param slotId    slot to book
     * @param patientId patient from the receptionist's own clinic
     * @param method    payment method with its details
     * @return the new appointment
     * @throws BusinessRuleException if the slot is gone, the patient belongs to another clinic or payment fails
     */
    public AppointmentView book(User actor, long slotId, long patientId, PaymentMethod method) {
        requireRole(actor, Role.RECEPTIONIST, "book appointments");
        Patient patient = repos.patients().findById(patientId)
                .filter(p -> p.clinicId() == actor.enterpriseId())
                .orElseThrow(() -> new BusinessRuleException("Choose one of your clinic's patients."));
        Slot slot = repos.slots().findById(slotId).orElseThrow(() -> new BusinessRuleException("Slot not found."));
        if (method == null) {
            throw new BusinessRuleException("Choose a payment method.");
        }
        method.validate(slot.fee());
        return repos.unitOfWork().run(() -> {
            Slot current = repos.slots().findById(slotId).orElseThrow();
            if (current.status() != SlotStatus.OPEN || !current.start().isAfter(LocalDateTime.now(clock))) {
                throw new SlotTakenException();
            }
            LocalDateTime now = LocalDateTime.now(clock);
            Appointment a = repos.appointments().insert(new Appointment(0, slotId, patientId, actor.enterpriseId(),
                    AppointmentStatus.BOOKED, "", now));
            Payment pay = repos.payments().insert(new Payment(0, a.id(), method.kind(), current.fee(),
                    method.reference(), now));
            repos.slots().update(current.withStatus(SlotStatus.BOOKED));
            return view(a, current, pay);
        });
    }

    private AppointmentView view(Appointment a, Slot s, Payment pay) {
        return new AppointmentView(a, s, repos.patients().findById(a.patientId()).orElseThrow(),
                repos.users().findById(s.practitionerId()).orElseThrow(),
                repos.enterprises().findById(a.clinicId()).orElseThrow(), pay);
    }

    private AppointmentView view(Appointment a) {
        return view(a, repos.slots().findById(a.slotId()).orElseThrow(),
                repos.payments().findByAppointment(a.id()).orElse(null));
    }

    private Appointment ownBooked(User actor, long appointmentId) {
        requireRole(actor, Role.RECEPTIONIST, "change appointments");
        Appointment a = repos.appointments().findById(appointmentId)
                .filter(x -> x.clinicId() == actor.enterpriseId())
                .orElseThrow(() -> new BusinessRuleException("Appointment not found."));
        if (a.status() != AppointmentStatus.BOOKED) {
            throw new BusinessRuleException("Only booked appointments can be changed.");
        }
        return a;
    }

    private void requireNotice(Slot slot) {
        if (Duration.between(LocalDateTime.now(clock), slot.start()).compareTo(Duration.ofHours(CANCEL_NOTICE_HOURS)) < 0) {
            throw new BusinessRuleException("Appointments can only be cancelled or rescheduled at least "
                    + CANCEL_NOTICE_HOURS + " hours ahead.");
        }
    }

    /**
     * Cancels an appointment at least 24 hours ahead and reopens its slot for every clinic.
     *
     * @param actor         signed-in receptionist
     * @param appointmentId appointment to cancel
     */
    public void cancel(User actor, long appointmentId) {
        Appointment a = ownBooked(actor, appointmentId);
        Slot slot = repos.slots().findById(a.slotId()).orElseThrow();
        requireNotice(slot);
        repos.unitOfWork().run(() -> {
            repos.appointments().update(a.withStatus(AppointmentStatus.CANCELLED));
            repos.slots().update(slot.withStatus(SlotStatus.OPEN));
            return null;
        });
    }

    /**
     * Moves an appointment to another open slot. The original slot reopens and the payment stays with the appointment.
     *
     * @param actor         signed-in receptionist
     * @param appointmentId appointment to move
     * @param newSlotId     open slot to move to
     */
    public void reschedule(User actor, long appointmentId, long newSlotId) {
        Appointment a = ownBooked(actor, appointmentId);
        Slot old = repos.slots().findById(a.slotId()).orElseThrow();
        requireNotice(old);
        if (newSlotId == old.id()) {
            throw new BusinessRuleException("Choose a different slot.");
        }
        repos.unitOfWork().run(() -> {
            Slot target = repos.slots().findById(newSlotId).orElseThrow(() -> new BusinessRuleException("Slot not found."));
            if (target.status() != SlotStatus.OPEN || !target.start().isAfter(LocalDateTime.now(clock))) {
                throw new SlotTakenException();
            }
            repos.appointments().update(a.withSlot(newSlotId));
            repos.slots().update(target.withStatus(SlotStatus.BOOKED));
            repos.slots().update(old.withStatus(SlotStatus.OPEN));
            return null;
        });
    }

    /**
     * @param actor receptionist or clinic admin
     * @return appointments of the actor's own clinic, newest session first
     */
    public List<AppointmentView> clinicAppointments(User actor) {
        if (actor == null || (actor.role() != Role.RECEPTIONIST && actor.role() != Role.CLINIC_ADMIN)) {
            throw new BusinessRuleException("Only clinic staff can view clinic appointments.");
        }
        return repos.appointments().findByClinic(actor.enterpriseId()).stream().map(this::view)
                .sorted(Comparator.comparing((AppointmentView v) -> v.slot().start()).reversed()).toList();
    }

    /**
     * @param actor signed-in practitioner
     * @param day   day to show, or {@code null} for all days
     * @return only this practitioner's appointments (patient details are limited to these), by start time
     */
    public List<AppointmentView> practitionerAppointments(User actor, LocalDate day) {
        requireRole(actor, Role.PRACTITIONER, "view practitioner appointments");
        return repos.appointments().findAll().stream().map(this::view)
                .filter(v -> v.slot().practitionerId() == actor.id())
                .filter(v -> v.appointment().status() != AppointmentStatus.CANCELLED)
                .filter(v -> day == null || v.slot().start().toLocalDate().equals(day))
                .sorted(Comparator.comparing((AppointmentView v) -> v.slot().start())).toList();
    }

    /**
     * Records the outcome of a session and optional consultation notes.
     *
     * @param actor         signed-in practitioner who owns the appointment
     * @param appointmentId appointment
     * @param outcome       COMPLETED or NO_SHOW
     * @param notes         consultation notes, may be empty
     */
    public void recordOutcome(User actor, long appointmentId, AppointmentStatus outcome, String notes) {
        requireRole(actor, Role.PRACTITIONER, "record session outcomes");
        if (outcome != AppointmentStatus.COMPLETED && outcome != AppointmentStatus.NO_SHOW) {
            throw new BusinessRuleException("An outcome must be Completed or No-Show.");
        }
        Appointment a = repos.appointments().findById(appointmentId).orElseThrow(
                () -> new BusinessRuleException("Appointment not found."));
        Slot slot = repos.slots().findById(a.slotId()).orElseThrow();
        if (slot.practitionerId() != actor.id()) {
            throw new BusinessRuleException("You can only update your own appointments.");
        }
        if (a.status() != AppointmentStatus.BOOKED) {
            throw new BusinessRuleException("This appointment has already been closed.");
        }
        repos.appointments().update(a.withStatus(outcome).withNotes(notes == null ? "" : notes.trim()));
    }
}
