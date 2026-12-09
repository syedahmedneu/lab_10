package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.Payment;
import com.mycompany.lab_10.model.PaymentKind;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Utilisation, booking and revenue reports for the agency and for each clinic.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ReportService {

    /**
     * One practitioner's utilisation.
     *
     * @param practitioner practitioner
     * @param published    slots made available in the period (open or booked)
     * @param booked       slots that were booked and not cancelled
     * @param completed    sessions completed
     * @param noShow       patients who did not attend
     */
    public record PractitionerRow(User practitioner, int published, int booked, int completed, int noShow) {
        /** @return booked as a percentage of published, 0 when nothing was published */
        public double utilisation() {
            return published == 0 ? 0 : booked * 100.0 / published;
        }
    }

    /**
     * One clinic's bookings.
     *
     * @param clinic    clinic
     * @param bookings  appointments booked in the period (excluding cancelled)
     * @param completed completed sessions
     * @param lost      cancelled or no-show appointments
     * @param revenue   fees recorded for non-cancelled appointments
     */
    public record ClinicRow(Enterprise clinic, int bookings, int completed, int lost, BigDecimal revenue) { }

    private final Repositories repos;

    /**
     * @param repos data access
     */
    public ReportService(Repositories repos) {
        this.repos = repos;
    }

    private Slot slotOf(Appointment a) {
        return repos.slots().findById(a.slotId()).orElseThrow();
    }

    private boolean inRange(Slot s, LocalDate from, LocalDate to) {
        LocalDate d = s.start().toLocalDate();
        return !d.isBefore(from) && !d.isAfter(to);
    }

    /**
     * Utilisation per practitioner for the agency.
     *
     * @param actor signed-in Agency Admin
     * @param from  first day
     * @param to    last day
     * @return one row per practitioner
     */
    public List<PractitionerRow> practitionerUtilisation(User actor, LocalDate from, LocalDate to) {
        if (actor == null || actor.role() != Role.AGENCY_ADMIN) {
            throw new BusinessRuleException("Only Agency Admins can view agency reports.");
        }
        if (to.isBefore(from)) {
            throw new BusinessRuleException("The end date is before the start date.");
        }
        List<Appointment> all = repos.appointments().findAll();
        return repos.users().findByRole(Role.PRACTITIONER).stream().map(p -> {
            List<Slot> slots = repos.slots().findByPractitioner(p.id(), from.atStartOfDay(), to.plusDays(1).atStartOfDay());
            int published = (int) slots.stream().filter(s -> s.status() == SlotStatus.OPEN
                    || s.status() == SlotStatus.BOOKED).count();
            List<Appointment> mine = all.stream().filter(a -> slotOf(a).practitionerId() == p.id()
                    && inRange(slotOf(a), from, to)).toList();
            return new PractitionerRow(p, published,
                    (int) mine.stream().filter(a -> a.status() != AppointmentStatus.CANCELLED).count(),
                    count(mine, AppointmentStatus.COMPLETED), count(mine, AppointmentStatus.NO_SHOW));
        }).toList();
    }

    private static int count(List<Appointment> list, AppointmentStatus s) {
        return (int) list.stream().filter(a -> a.status() == s).count();
    }

    /**
     * Booking and revenue totals per clinic.
     *
     * @param actor signed-in Agency Admin, or Clinic Admin (limited to their own clinic)
     * @param from  first day
     * @param to    last day
     * @return one row per visible clinic
     */
    public List<ClinicRow> clinicSummary(User actor, LocalDate from, LocalDate to) {
        if (actor == null || (actor.role() != Role.AGENCY_ADMIN && actor.role() != Role.CLINIC_ADMIN)) {
            throw new BusinessRuleException("You do not have access to booking reports.");
        }
        List<Enterprise> clinics = repos.enterprises().findByType(com.mycompany.lab_10.model.EnterpriseType.CLINIC)
                .stream().filter(c -> actor.role() == Role.AGENCY_ADMIN || c.id() == actor.enterpriseId()).toList();
        return clinics.stream().map(c -> {
            List<Appointment> list = repos.appointments().findByClinic(c.id()).stream()
                    .filter(a -> inRange(slotOf(a), from, to)).toList();
            BigDecimal revenue = list.stream().filter(a -> a.status() != AppointmentStatus.CANCELLED)
                    .map(a -> repos.payments().findByAppointment(a.id()).map(Payment::amount).orElse(BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new ClinicRow(c, (int) list.stream().filter(a -> a.status() != AppointmentStatus.CANCELLED).count(),
                    count(list, AppointmentStatus.COMPLETED),
                    count(list, AppointmentStatus.CANCELLED) + count(list, AppointmentStatus.NO_SHOW), revenue);
        }).toList();
    }

    /**
     * Revenue split by payment method for one clinic.
     *
     * @param actor signed-in Clinic Admin
     * @param from  first day
     * @param to    last day
     * @return revenue per payment kind
     */
    public Map<PaymentKind, BigDecimal> revenueByMethod(User actor, LocalDate from, LocalDate to) {
        if (actor == null || actor.role() != Role.CLINIC_ADMIN) {
            throw new BusinessRuleException("Only a Clinic Admin can view clinic revenue.");
        }
        Map<PaymentKind, BigDecimal> out = new EnumMap<>(PaymentKind.class);
        for (PaymentKind k : PaymentKind.values()) {
            out.put(k, BigDecimal.ZERO);
        }
        for (Appointment a : repos.appointments().findByClinic(actor.enterpriseId())) {
            if (a.status() == AppointmentStatus.CANCELLED || !inRange(slotOf(a), from, to)) {
                continue;
            }
            repos.payments().findByAppointment(a.id()).ifPresent(p -> out.merge(p.kind(), p.amount(), BigDecimal::add));
        }
        return out;
    }

    /**
     * Formats rows as CSV text.
     *
     * @param header column titles
     * @param rows   cell values
     * @return CSV with quoting where needed
     */
    public static String toCsv(String[] header, List<String[]> rows) {
        StringBuilder sb = new StringBuilder(String.join(",", header)).append('\n');
        for (String[] r : rows) {
            for (int i = 0; i < r.length; i++) {
                String c = r[i] == null ? "" : r[i];
                sb.append(i > 0 ? "," : "").append(c.contains(",") || c.contains("\"")
                        ? "\"" + c.replace("\"", "\"\"") + "\"" : c);
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
