package com.mycompany.lab_10.dao.memory;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.EnterpriseType;
import com.mycompany.lab_10.model.Equipment;
import com.mycompany.lab_10.model.EquipmentReport;
import com.mycompany.lab_10.model.Notification;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.Payment;
import com.mycompany.lab_10.model.PaymentKind;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.util.PasswordHasher;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * Demo data loaded into the in-memory store so every screen has something to show.
 * Dates are relative to the clock: the current and next working weeks.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class SampleData {

    /** Password shared by all demo accounts. */
    public static final String PASSWORD = "carelink-demo";
    public static final String AGENCY_ADMIN_EMAIL = "sarah.jenkins@carelink.org";
    public static final String PRACTITIONER_EMAIL = "aisha.patel@carelink.org";
    public static final String CLINIC_ADMIN_EMAIL = "david.okoro@northgatephysio.org";
    public static final String RECEPTIONIST_EMAIL = "claire.bennett@riversideclinic.org";

    private SampleData() {
    }

    private static User user(Repositories r, String name, String email, Role role, long ent, String specialty,
            String hash) {
        return r.users().insert(new User(0, name, email, hash, role, ent, true, specialty));
    }

    /**
     * Fills the repositories.
     *
     * @param r     empty repositories
     * @param clock time source
     */
    public static void load(Repositories r, Clock clock) {
        String hash = PasswordHasher.hash(PASSWORD);
        LocalDateTime now = LocalDateTime.now(clock);
        Enterprise agency = r.enterprises().insert(new Enterprise(0, "CareLink Agency", EnterpriseType.AGENCY, ""));
        Enterprise riverside = r.enterprises().insert(new Enterprise(0, "Riverside Clinic", EnterpriseType.CLINIC,
                "12 Mill Lane, Riverside"));
        Enterprise northgate = r.enterprises().insert(new Enterprise(0, "Northgate Physio", EnterpriseType.CLINIC,
                "48 North Gate Road"));
        Enterprise harbour = r.enterprises().insert(new Enterprise(0, "Harbour Medical Centre",
                EnterpriseType.CLINIC, "3 Harbour Street"));

        user(r, "Sarah Jenkins", AGENCY_ADMIN_EMAIL, Role.AGENCY_ADMIN, agency.id(), null, hash);
        User aisha = user(r, "Dr. Aisha Patel", PRACTITIONER_EMAIL, Role.PRACTITIONER, agency.id(),
                "General Practice", hash);
        User elena = user(r, "Elena Rostova PT", "elena.rostova@carelink.org", Role.PRACTITIONER, agency.id(),
                "Physiotherapy", hash);
        User marcus = user(r, "Dr. Marcus Chen", "marcus.chen@carelink.org", Role.PRACTITIONER, agency.id(),
                "Sports Medicine", hash);
        User priya = user(r, "Dr. Priya Raman", "priya.raman@carelink.org", Role.PRACTITIONER, agency.id(),
                "General Practice", hash);
        User claire = user(r, "Claire Bennett", RECEPTIONIST_EMAIL, Role.RECEPTIONIST, riverside.id(), null, hash);
        user(r, "Owen Price", "owen.price@riversideclinic.org", Role.CLINIC_ADMIN, riverside.id(), null, hash);
        user(r, "David Okoro", CLINIC_ADMIN_EMAIL, Role.CLINIC_ADMIN, northgate.id(), null, hash);
        User maya = user(r, "Maya Lin", "maya.lin@northgatephysio.org", Role.RECEPTIONIST, northgate.id(), null, hash);
        user(r, "Jordan Hayes", "jordan.hayes@northgatephysio.org", Role.RECEPTIONIST, northgate.id(), null, hash);
        r.users().insert(new User(0, "Sam Whitlock", "sam.whitlock@northgatephysio.org", hash, Role.RECEPTIONIST,
                northgate.id(), false, null));
        user(r, "Helen Cho", "helen.cho@harbourmedical.org", Role.CLINIC_ADMIN, harbour.id(), null, hash);
        user(r, "Tom Baxter", "tom.baxter@harbourmedical.org", Role.RECEPTIONIST, harbour.id(), null, hash);

        List<Patient> riversidePatients = List.of(
                r.patients().insert(new Patient(0, riverside.id(), "Hannah Morrison", LocalDate.of(1984, 5, 14), "0412 889 201", "INS-774019")),
                r.patients().insert(new Patient(0, riverside.id(), "Callum Reid", LocalDate.of(1979, 11, 2), "0421 334 918", "")),
                r.patients().insert(new Patient(0, riverside.id(), "Priya Nair", LocalDate.of(1992, 7, 28), "0408 772 114", "INS-552310")));
        List<Patient> northgatePatients = List.of(
                r.patients().insert(new Patient(0, northgate.id(), "Thomas Gallagher", LocalDate.of(1971, 3, 9), "0433 100 552", "")),
                r.patients().insert(new Patient(0, northgate.id(), "Mei Tan", LocalDate.of(1988, 1, 30), "0455 620 118", "INS-110984")));
        r.patients().insert(new Patient(0, harbour.id(), "Ivan Petrov", LocalDate.of(1965, 12, 20), "0499 031 776", ""));

        // two working weeks of slots, 30 minute sessions in a morning and afternoon block
        LocalDate monday = LocalDate.now(clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        User[] docs = {aisha, elena, marcus, priya};
        int[] fees = {85, 110, 120, 85};
        List<Slot> slots = new ArrayList<>();
        for (int d = 0; d < 12; d++) {
            LocalDate day = monday.plusDays(d);
            if (day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            for (int p = 0; p < docs.length; p++) {
                for (LocalTime t : new LocalTime[] {LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0),
                    LocalTime.of(13, 0), LocalTime.of(13, 30), LocalTime.of(14, 0)}) {
                    LocalDateTime start = day.atTime(t);
                    slots.add(r.slots().insert(new Slot(0, docs[p].id(), start, start.plusMinutes(30),
                            BigDecimal.valueOf(fees[p]), SlotStatus.OPEN)));
                }
            }
        }
        // book some slots for clinics, in both the past and the future
        int i = 0;
        PaymentKind[] kinds = PaymentKind.values();
        for (Slot s : slots) {
            i++;
            if (i % 5 != 0) {
                continue;
            }
            boolean riversideBooking = i % 2 == 0;
            Enterprise clinic = riversideBooking ? riverside : northgate;
            List<Patient> pool = riversideBooking ? riversidePatients : northgatePatients;
            Patient patient = pool.get((i / 5) % pool.size());
            boolean past = s.start().isBefore(now);
            AppointmentStatus status = !past ? AppointmentStatus.BOOKED
                    : (i % 7 == 0 ? AppointmentStatus.NO_SHOW : AppointmentStatus.COMPLETED);
            // keep today's earlier sessions undecided so practitioners have something to record
            if (past && s.start().toLocalDate().equals(now.toLocalDate()) && i % 2 == 0) {
                status = AppointmentStatus.BOOKED;
            }
            Appointment a = r.appointments().insert(new Appointment(0, s.id(), patient.id(), clinic.id(), status,
                    status == AppointmentStatus.COMPLETED ? "Routine session completed." : "",
                    s.start().minusDays(3)));
            PaymentKind k = kinds[i % kinds.length];
            r.payments().insert(new Payment(0, a.id(), k, s.fee(),
                    k == PaymentKind.CARD ? "**** 4242" : k == PaymentKind.INSURANCE ? "INS-774019 (80% covered)"
                    : "Cash received $" + s.fee().setScale(2), a.createdAt()));
            r.slots().update(s.withStatus(SlotStatus.BOOKED));
        }

        Equipment us = r.equipment().insert(new Equipment(0, northgate.id(), "EQ-104", "Ultrasound Unit", "Room 2", true));
        r.equipment().insert(new Equipment(0, northgate.id(), "EQ-101", "Treatment Table", "Room 1", false));
        r.equipment().insert(new Equipment(0, northgate.id(), "EQ-108", "Shockwave Therapy Unit", "Room 2", false));
        Equipment tens = r.equipment().insert(new Equipment(0, northgate.id(), "EQ-112", "TENS Therapy Unit", "Room 1", false));
        r.equipment().insert(new Equipment(0, northgate.id(), "EQ-117", "Exercise Bike", "Gym", false));
        r.equipment().insert(new Equipment(0, riverside.id(), "EQ-201", "Treatment Table", "Room 4B", false));
        r.equipment().insert(new Equipment(0, riverside.id(), "EQ-205", "Ultrasound Unit", "Room 4B", false));
        r.equipment().insert(new Equipment(0, harbour.id(), "EQ-301", "Treatment Table", "Room 1", false));
        r.reports().insert(new EquipmentReport(0, us.id(), northgate.id(), elena.id(),
                "Probe calibration error", now.minusDays(2), false));
        r.reports().insert(new EquipmentReport(0, tens.id(), northgate.id(), marcus.id(),
                "Lead connector replaced", now.minusDays(7), true));

        r.notifications().insert(new Notification(0, 0, agency.id(), Role.AGENCY_ADMIN, "Welcome to CareLink",
                "Slots you publish appear to every partner clinic immediately.", false, now.minusHours(2), false));
        r.notifications().insert(new Notification(0, 0, northgate.id(), Role.CLINIC_ADMIN, "New fault report",
                "Elena Rostova PT reported Ultrasound Unit #EQ-104.", true, now.minusDays(2), false));
        r.notifications().insert(new Notification(0, claire.id(), 0, null, "Live slots",
                "Open slots update as other clinics book.", false, now.minusHours(1), false));
        r.notifications().insert(new Notification(0, maya.id(), 0, null, "Live slots",
                "Open slots update as other clinics book.", false, now.minusHours(1), false));
    }
}
