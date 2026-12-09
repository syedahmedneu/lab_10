package com.mycompany.lab_10.dao.memory;

import com.mycompany.lab_10.dao.AppointmentDao;
import com.mycompany.lab_10.dao.EnterpriseDao;
import com.mycompany.lab_10.dao.EquipmentDao;
import com.mycompany.lab_10.dao.EquipmentReportDao;
import com.mycompany.lab_10.dao.LeaveDao;
import com.mycompany.lab_10.dao.NotificationDao;
import com.mycompany.lab_10.dao.PatientDao;
import com.mycompany.lab_10.dao.PaymentDao;
import com.mycompany.lab_10.dao.SlotDao;
import com.mycompany.lab_10.dao.UnitOfWork;
import com.mycompany.lab_10.dao.UserDao;
import com.mycompany.lab_10.model.Appointment;
import com.mycompany.lab_10.model.AppointmentStatus;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.EnterpriseType;
import com.mycompany.lab_10.model.Equipment;
import com.mycompany.lab_10.model.EquipmentReport;
import com.mycompany.lab_10.model.Leave;
import com.mycompany.lab_10.model.Notification;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.Payment;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.BusinessRuleException;
import com.mycompany.lab_10.service.SlotTakenException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * In-memory implementations of every DAO. They enforce the same unique rules as the database
 * schema so services behave identically against either store.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class MemoryDaos {

    private final Object lock = new Object();

    public final EnterpriseDao enterprises = new EnterpriseDao() {
        private final MemoryTable<Enterprise> t = new MemoryTable<>(Enterprise::id);

        @Override
        public Enterprise insert(Enterprise e) {
            return t.insert(e, (r, id) -> new Enterprise(id, r.name(), r.type(), r.address()));
        }

        @Override
        public Optional<Enterprise> findById(long id) {
            return t.get(id);
        }

        @Override
        public List<Enterprise> findByType(EnterpriseType type) {
            return t.where(e -> e.type() == type);
        }
    };

    public final UserDao users = new UserDao() {
        private final MemoryTable<User> t = new MemoryTable<>(User::id);

        @Override
        public User insert(User u) {
            if (findByEmail(u.email()).isPresent()) {
                throw new BusinessRuleException("That email address is already in use.");
            }
            return t.insert(u, User::withId);
        }

        @Override
        public void update(User u) {
            t.put(u);
        }

        @Override
        public Optional<User> findById(long id) {
            return t.get(id);
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return t.where(u -> u.email().equalsIgnoreCase(email)).stream().findFirst();
        }

        @Override
        public List<User> findByEnterprise(long enterpriseId) {
            return t.where(u -> u.enterpriseId() == enterpriseId);
        }

        @Override
        public List<User> findByRole(Role role) {
            return t.where(u -> u.role() == role);
        }
    };

    public final PatientDao patients = new PatientDao() {
        private final MemoryTable<Patient> t = new MemoryTable<>(Patient::id);

        @Override
        public Patient insert(Patient p) {
            return t.insert(p, Patient::withId);
        }

        @Override
        public Optional<Patient> findById(long id) {
            return t.get(id);
        }

        @Override
        public List<Patient> findByClinic(long clinicId) {
            return t.where(p -> p.clinicId() == clinicId);
        }
    };

    public final SlotDao slots = new SlotDao() {
        private final MemoryTable<Slot> t = new MemoryTable<>(Slot::id);

        @Override
        public Slot insert(Slot s) {
            return t.insert(s, Slot::withId);
        }

        @Override
        public void update(Slot s) {
            t.put(s);
        }

        @Override
        public Optional<Slot> findById(long id) {
            return t.get(id);
        }

        @Override
        public List<Slot> findByPractitioner(long practitionerId, LocalDateTime from, LocalDateTime to) {
            return t.where(s -> s.practitionerId() == practitionerId && !s.start().isBefore(from)
                    && s.start().isBefore(to)).stream().sorted(Comparator.comparing(Slot::start)).toList();
        }

        @Override
        public List<Slot> findByStatus(SlotStatus status) {
            return t.where(s -> s.status() == status).stream().sorted(Comparator.comparing(Slot::start)).toList();
        }
    };

    public final LeaveDao leaves = new LeaveDao() {
        private final MemoryTable<Leave> t = new MemoryTable<>(Leave::id);

        @Override
        public Leave insert(Leave l) {
            return t.insert(l, Leave::withId);
        }

        @Override
        public List<Leave> findByPractitioner(long practitionerId) {
            return t.where(l -> l.practitionerId() == practitionerId);
        }
    };

    public final AppointmentDao appointments = new AppointmentDao() {
        private final MemoryTable<Appointment> t = new MemoryTable<>(Appointment::id);

        private void checkUnique(Appointment a) {
            boolean taken = t.where(x -> x.slotId() == a.slotId() && x.id() != a.id()
                    && x.status() != AppointmentStatus.CANCELLED).size() > 0;
            if (taken && a.status() != AppointmentStatus.CANCELLED) {
                throw new SlotTakenException();
            }
        }

        @Override
        public Appointment insert(Appointment a) {
            synchronized (lock) {
                checkUnique(a);
                return t.insert(a, Appointment::withId);
            }
        }

        @Override
        public void update(Appointment a) {
            synchronized (lock) {
                checkUnique(a);
                t.put(a);
            }
        }

        @Override
        public Optional<Appointment> findById(long id) {
            return t.get(id);
        }

        @Override
        public Optional<Appointment> findActiveBySlot(long slotId) {
            return t.where(a -> a.slotId() == slotId && a.status() != AppointmentStatus.CANCELLED).stream()
                    .findFirst();
        }

        @Override
        public List<Appointment> findByClinic(long clinicId) {
            return t.where(a -> a.clinicId() == clinicId);
        }

        @Override
        public List<Appointment> findAll() {
            return t.where(a -> true);
        }
    };

    public final PaymentDao payments = new PaymentDao() {
        private final MemoryTable<Payment> t = new MemoryTable<>(Payment::id);

        @Override
        public Payment insert(Payment p) {
            synchronized (lock) {
                if (findByAppointment(p.appointmentId()).isPresent()) {
                    throw new BusinessRuleException("This appointment already has a payment.");
                }
                return t.insert(p, Payment::withId);
            }
        }

        @Override
        public Optional<Payment> findByAppointment(long appointmentId) {
            return t.where(p -> p.appointmentId() == appointmentId).stream().findFirst();
        }

        @Override
        public List<Payment> findAll() {
            return t.where(p -> true);
        }
    };

    public final EquipmentDao equipment = new EquipmentDao() {
        private final MemoryTable<Equipment> t = new MemoryTable<>(Equipment::id);

        @Override
        public Equipment insert(Equipment e) {
            return t.insert(e, Equipment::withId);
        }

        @Override
        public void update(Equipment e) {
            t.put(e);
        }

        @Override
        public Optional<Equipment> findById(long id) {
            return t.get(id);
        }

        @Override
        public List<Equipment> findByClinic(long clinicId) {
            return t.where(e -> e.clinicId() == clinicId);
        }
    };

    public final EquipmentReportDao reports = new EquipmentReportDao() {
        private final MemoryTable<EquipmentReport> t = new MemoryTable<>(EquipmentReport::id);

        @Override
        public EquipmentReport insert(EquipmentReport r) {
            return t.insert(r, EquipmentReport::withId);
        }

        @Override
        public void update(EquipmentReport r) {
            t.put(r);
        }

        @Override
        public Optional<EquipmentReport> findById(long id) {
            return t.get(id);
        }

        @Override
        public List<EquipmentReport> findByClinic(long clinicId) {
            return t.where(r -> r.clinicId() == clinicId).stream()
                    .sorted(Comparator.comparing(EquipmentReport::reportedAt).reversed()).toList();
        }

        @Override
        public List<EquipmentReport> findByPractitioner(long practitionerId) {
            return t.where(r -> r.practitionerId() == practitionerId).stream()
                    .sorted(Comparator.comparing(EquipmentReport::reportedAt).reversed()).toList();
        }
    };

    public final NotificationDao notifications = new NotificationDao() {
        private final MemoryTable<Notification> t = new MemoryTable<>(Notification::id);

        @Override
        public Notification insert(Notification n) {
            return t.insert(n, Notification::withId);
        }

        @Override
        public void update(Notification n) {
            t.put(n);
        }

        @Override
        public List<Notification> findAll() {
            return t.where(n -> true).stream().sorted(Comparator.comparing(Notification::createdAt).reversed())
                    .toList();
        }
    };

    /** @return all DAOs bundled for the services */
    public com.mycompany.lab_10.dao.Repositories repositories() {
        return new com.mycompany.lab_10.dao.Repositories(enterprises, users, patients, slots, leaves, appointments,
                payments, equipment, reports, notifications, unitOfWork);
    }

    /** Unit of work that serialises writers; nothing is partially applied because failures throw before writes. */
    public final UnitOfWork unitOfWork = new UnitOfWork() {
        @Override
        public <T> T run(Supplier<T> work) {
            synchronized (lock) {
                return work.get();
            }
        }
    };
}
