package com.mycompany.lab_10.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.mycompany.lab_10.dao.jdbc.Database;
import com.mycompany.lab_10.dao.jdbc.JdbcDaos;
import com.mycompany.lab_10.dao.jdbc.SchemaInstaller;
import com.mycompany.lab_10.dao.memory.SampleData;
import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.CashPayment;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.EnterpriseType;
import com.mycompany.lab_10.model.Notification;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.Payment;
import com.mycompany.lab_10.model.PaymentKind;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.BusinessRuleException;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.service.SlotTakenException;
import com.mycompany.lab_10.support.World;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration tests for the MySQL DAOs. They run only when {@code config/db.test.properties} points at a
 * throwaway database whose name contains "test", because every table is wiped before each test.
 *
 * @author syedahmed
 * @version 1.0
 */
class JdbcDaosTest {

    private static final Path CONFIG = Path.of("config", "db.test.properties");
    private static final String[] TABLES = {"notification", "equipment_report", "equipment", "payment",
        "appointment", "practitioner_leave", "slot", "patient", "app_user", "enterprise"};

    private Database db;
    private Repositories repos;
    private final LocalDateTime t0 = LocalDateTime.of(2026, 3, 10, 9, 0);

    @BeforeEach
    void connectAndWipe() throws Exception {
        assumeTrue(Files.isReadable(CONFIG), "config/db.test.properties not found; skipping MySQL tests");
        Properties p = new Properties();
        try (var in = Files.newInputStream(CONFIG)) {
            p.load(in);
        }
        assumeTrue(p.getProperty("url", "").toLowerCase().contains("test"),
                "refusing to wipe a database whose url does not contain 'test'");
        db = Database.fromConfigFile(CONFIG);
        SchemaInstaller.install(db);
        try (Connection c = db.open(); Statement st = c.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String t : TABLES) {
                st.execute("TRUNCATE TABLE " + t);
            }
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        repos = new JdbcDaos(db).repositories();
    }

    private record Base(Enterprise clinic, User practitioner, Patient patient, Slot slot) { }

    private Base base() {
        Enterprise agency = repos.enterprises().insert(new Enterprise(0, "Agency", EnterpriseType.AGENCY, ""));
        Enterprise clinic = repos.enterprises().insert(new Enterprise(0, "Clinic", EnterpriseType.CLINIC, "1 Road"));
        User doc = repos.users().insert(new User(0, "Dr Test", "doc@test.org", "hash", Role.PRACTITIONER,
                agency.id(), true, "GP"));
        Patient patient = repos.patients().insert(new Patient(0, clinic.id(), "Pat", LocalDate.of(1990, 1, 1),
                "0412345678", ""));
        Slot slot = repos.slots().insert(new Slot(0, doc.id(), t0, t0.plusMinutes(30), new BigDecimal("85.00"),
                SlotStatus.OPEN));
        return new Base(clinic, doc, patient, slot);
    }

    private Appointment appointment(Base b, Slot slot) {
        return repos.appointments().insert(new Appointment(0, slot.id(), b.patient().id(), b.clinic().id(),
                AppointmentStatus.BOOKED, "", t0.minusDays(1)));
    }

    @Test
    void rowsRoundTripWithEveryFieldIntact() {
        Base b = base();
        assertEquals(b.clinic(), repos.enterprises().findById(b.clinic().id()).orElseThrow());
        assertEquals(b.practitioner(), repos.users().findByEmail("DOC@test.org").orElseThrow());
        assertEquals(b.patient(), repos.patients().findById(b.patient().id()).orElseThrow());
        Slot stored = repos.slots().findById(b.slot().id()).orElseThrow();
        assertEquals(b.slot().start(), stored.start());
        assertEquals(0, b.slot().fee().compareTo(stored.fee()));
        assertEquals(List.of(b.clinic()), repos.enterprises().findByType(EnterpriseType.CLINIC));
        assertEquals(1, repos.users().findByRole(Role.PRACTITIONER).size());
    }

    @Test
    void slotQueriesFilterByRangeAndStatus() {
        Base b = base();
        assertEquals(1, repos.slots().findByPractitioner(b.practitioner().id(), t0.minusHours(1), t0.plusHours(1)).size());
        assertTrue(repos.slots().findByPractitioner(b.practitioner().id(), t0.plusHours(1), t0.plusHours(2)).isEmpty());
        repos.slots().update(b.slot().withStatus(SlotStatus.BOOKED));
        assertTrue(repos.slots().findByStatus(SlotStatus.OPEN).isEmpty());
        assertEquals(1, repos.slots().findByStatus(SlotStatus.BOOKED).size());
    }

    @Test
    void duplicateEmailBecomesBusinessRuleError() {
        Base b = base();
        assertThrows(BusinessRuleException.class, () -> repos.users().insert(new User(0, "Other", "doc@test.org",
                "h", Role.RECEPTIONIST, b.clinic().id(), true, null)));
    }

    @Test
    void secondLiveAppointmentOnASlotIsRejectedButCancelledOnesDoNotBlock() {
        Base b = base();
        Appointment first = appointment(b, b.slot());
        assertThrows(SlotTakenException.class, () -> appointment(b, b.slot()));
        repos.appointments().update(first.withStatus(AppointmentStatus.CANCELLED));
        assertTrue(repos.appointments().findActiveBySlot(b.slot().id()).isEmpty());
        Appointment second = appointment(b, b.slot());
        assertEquals(second.id(), repos.appointments().findActiveBySlot(b.slot().id()).orElseThrow().id());
        assertEquals(2, repos.appointments().findByClinic(b.clinic().id()).size());
    }

    @Test
    void onePaymentPerAppointment() {
        Base b = base();
        Appointment a = appointment(b, b.slot());
        repos.payments().insert(new Payment(0, a.id(), PaymentKind.CARD, new BigDecimal("85.00"), "**** 4242", t0));
        assertThrows(RuntimeException.class, () -> repos.payments().insert(new Payment(0, a.id(),
                PaymentKind.CASH, new BigDecimal("85.00"), "", t0)));
        assertEquals(PaymentKind.CARD, repos.payments().findByAppointment(a.id()).orElseThrow().kind());
    }

    @Test
    void unitOfWorkRollsBackEverythingOnFailure() {
        Base b = base();
        assertThrows(IllegalStateException.class, () -> repos.unitOfWork().run(() -> {
            appointment(b, b.slot());
            repos.slots().update(b.slot().withStatus(SlotStatus.BOOKED));
            throw new IllegalStateException("boom");
        }));
        assertTrue(repos.appointments().findAll().isEmpty());
        assertEquals(SlotStatus.OPEN, repos.slots().findById(b.slot().id()).orElseThrow().status());
    }

    @Test
    void unitOfWorkCommitsOnSuccess() {
        Base b = base();
        repos.unitOfWork().run(() -> {
            appointment(b, b.slot());
            repos.slots().update(b.slot().withStatus(SlotStatus.BOOKED));
            return null;
        });
        assertEquals(1, repos.appointments().findAll().size());
        assertEquals(SlotStatus.BOOKED, repos.slots().findById(b.slot().id()).orElseThrow().status());
    }

    @Test
    void notificationAddressingSurvivesStorage() {
        Base b = base();
        repos.notifications().insert(new Notification(0, b.practitioner().id(), 0, null, "Personal", "m", false, t0, false));
        repos.notifications().insert(new Notification(0, 0, b.clinic().id(), Role.CLINIC_ADMIN, "Role", "m", true,
                t0.plusHours(1), false));
        List<Notification> all = repos.notifications().findAll();
        assertEquals("Role", all.get(0).title());
        assertEquals(0, all.get(0).userId());
        assertEquals(Role.CLINIC_ADMIN, all.get(0).role());
        assertEquals(b.practitioner().id(), all.get(1).userId());
        assertEquals(null, all.get(1).role());
        repos.notifications().update(all.get(0).markRead());
        assertTrue(repos.notifications().findAll().get(0).read());
    }

    @Test
    void fullApplicationRunsOnMysqlAndSurvivesABookingRace() throws InterruptedException {
        SampleData.load(repos, World.CLOCK);
        Services s = new Services(repos, World.CLOCK);
        User claire = repos.users().findByEmail(SampleData.RECEPTIONIST_EMAIL).orElseThrow();
        User maya = repos.users().findByEmail("maya.lin@northgatephysio.org").orElseThrow();
        Patient cp = s.patients.list(claire).get(0);
        Patient mp = s.patients.list(maya).get(0);
        Slot slot = s.booking.openSlots(null, null, null).stream()
                .filter(v -> v.slot().start().isAfter(World.CLOCK.instant().atZone(java.time.ZoneOffset.UTC)
                        .toLocalDateTime().plusDays(2))).findFirst().orElseThrow().slot();

        AtomicInteger wins = new AtomicInteger();
        CountDownLatch go = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            boolean riverside = i % 2 == 0;
            Thread t = new Thread(() -> {
                try {
                    go.await();
                    s.booking.book(riverside ? claire : maya, slot.id(), (riverside ? cp : mp).id(),
                            new CashPayment(slot.fee()));
                    wins.incrementAndGet();
                } catch (BusinessRuleException e) {
                    // lost the race
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads.add(t);
            t.start();
        }
        go.countDown();
        for (Thread t : threads) {
            t.join();
        }
        assertEquals(1, wins.get());
        assertEquals(SlotStatus.BOOKED, repos.slots().findById(slot.id()).orElseThrow().status());
        assertFalse(repos.payments().findAll().isEmpty());
        assertEquals(1, repos.appointments().findAll().stream()
                .filter(a -> a.slotId() == slot.id() && a.status() != AppointmentStatus.CANCELLED).count());
    }
}
