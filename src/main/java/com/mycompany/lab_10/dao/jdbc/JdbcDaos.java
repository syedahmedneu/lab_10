package com.mycompany.lab_10.dao.jdbc;

import com.mycompany.lab_10.dao.AppointmentDao;
import com.mycompany.lab_10.dao.EnterpriseDao;
import com.mycompany.lab_10.dao.EquipmentDao;
import com.mycompany.lab_10.dao.EquipmentReportDao;
import com.mycompany.lab_10.dao.LeaveDao;
import com.mycompany.lab_10.dao.NotificationDao;
import com.mycompany.lab_10.dao.PatientDao;
import com.mycompany.lab_10.dao.PaymentDao;
import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.dao.SlotDao;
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
import com.mycompany.lab_10.model.PaymentKind;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.Slot;
import com.mycompany.lab_10.model.SlotStatus;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.BusinessRuleException;
import com.mycompany.lab_10.service.SlotTakenException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * MySQL implementations of every DAO, using prepared statements throughout. The unique rules the
 * services rely on (one live appointment per slot, one payment per appointment, unique emails) are
 * enforced by the schema, and violations are reported as the same exceptions the in-memory store throws.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class JdbcDaos {

    private final Database db;

    /**
     * @param db connection source and transaction manager
     */
    public JdbcDaos(Database db) {
        this.db = db;
    }

    /**
     * @return the full repository set backed by MySQL
     */
    public Repositories repositories() {
        return new Repositories(enterprises, users, patients, slots, leaves, appointments, payments, equipment,
                reports, notifications, db);
    }

    private static Timestamp ts(LocalDateTime value) {
        return Timestamp.valueOf(value);
    }

    private static LocalDateTime dateTime(ResultSet rs, String column) throws SQLException {
        return rs.getTimestamp(column).toLocalDateTime();
    }

    private static void nullableId(PreparedStatement ps, int index, long id) throws SQLException {
        if (id == 0) {
            ps.setNull(index, Types.BIGINT);
        } else {
            ps.setLong(index, id);
        }
    }

    private final EnterpriseDao enterprises = new EnterpriseDao() {
        private Enterprise map(ResultSet rs) throws SQLException {
            return new Enterprise(rs.getLong("id"), rs.getString("name"),
                    EnterpriseType.valueOf(rs.getString("type")), rs.getString("address"));
        }

        @Override
        public Enterprise insert(Enterprise e) {
            long id = db.insert("INSERT INTO enterprise (name, type, address) VALUES (?, ?, ?)", ps -> {
                ps.setString(1, e.name());
                ps.setString(2, e.type().name());
                ps.setString(3, e.address() == null ? "" : e.address());
            });
            return new Enterprise(id, e.name(), e.type(), e.address());
        }

        @Override
        public Optional<Enterprise> findById(long id) {
            return db.queryOne("SELECT * FROM enterprise WHERE id = ?", ps -> ps.setLong(1, id), this::map);
        }

        @Override
        public List<Enterprise> findByType(EnterpriseType type) {
            return db.query("SELECT * FROM enterprise WHERE type = ? ORDER BY id",
                    ps -> ps.setString(1, type.name()), this::map);
        }
    };

    private final UserDao users = new UserDao() {
        private User map(ResultSet rs) throws SQLException {
            return new User(rs.getLong("id"), rs.getString("name"), rs.getString("email"),
                    rs.getString("password_hash"), Role.valueOf(rs.getString("role")),
                    rs.getLong("enterprise_id"), rs.getBoolean("active"), rs.getString("specialty"));
        }

        @Override
        public User insert(User u) {
            try {
                long id = db.insert("INSERT INTO app_user (name, email, password_hash, role, enterprise_id, active,"
                        + " specialty) VALUES (?, ?, ?, ?, ?, ?, ?)", ps -> {
                            ps.setString(1, u.name());
                            ps.setString(2, u.email());
                            ps.setString(3, u.passwordHash());
                            ps.setString(4, u.role().name());
                            ps.setLong(5, u.enterpriseId());
                            ps.setBoolean(6, u.active());
                            ps.setString(7, u.specialty());
                        });
                return u.withId(id);
            } catch (DataAccessException e) {
                if (e.isDuplicateKey()) {
                    throw new BusinessRuleException("That email address is already in use.");
                }
                throw e;
            }
        }

        @Override
        public void update(User u) {
            try {
                db.update("UPDATE app_user SET name = ?, email = ?, password_hash = ?, role = ?, enterprise_id = ?,"
                        + " active = ?, specialty = ? WHERE id = ?", ps -> {
                            ps.setString(1, u.name());
                            ps.setString(2, u.email());
                            ps.setString(3, u.passwordHash());
                            ps.setString(4, u.role().name());
                            ps.setLong(5, u.enterpriseId());
                            ps.setBoolean(6, u.active());
                            ps.setString(7, u.specialty());
                            ps.setLong(8, u.id());
                        });
            } catch (DataAccessException e) {
                if (e.isDuplicateKey()) {
                    throw new BusinessRuleException("That email address is already in use.");
                }
                throw e;
            }
        }

        @Override
        public Optional<User> findById(long id) {
            return db.queryOne("SELECT * FROM app_user WHERE id = ?", ps -> ps.setLong(1, id), this::map);
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return db.queryOne("SELECT * FROM app_user WHERE LOWER(email) = LOWER(?)",
                    ps -> ps.setString(1, email), this::map);
        }

        @Override
        public List<User> findByEnterprise(long enterpriseId) {
            return db.query("SELECT * FROM app_user WHERE enterprise_id = ? ORDER BY id",
                    ps -> ps.setLong(1, enterpriseId), this::map);
        }

        @Override
        public List<User> findByRole(Role role) {
            return db.query("SELECT * FROM app_user WHERE role = ? ORDER BY id",
                    ps -> ps.setString(1, role.name()), this::map);
        }
    };

    private final PatientDao patients = new PatientDao() {
        private Patient map(ResultSet rs) throws SQLException {
            return new Patient(rs.getLong("id"), rs.getLong("clinic_id"), rs.getString("name"),
                    rs.getDate("date_of_birth").toLocalDate(), rs.getString("phone"), rs.getString("insurance_id"));
        }

        @Override
        public Patient insert(Patient p) {
            long id = db.insert("INSERT INTO patient (clinic_id, name, date_of_birth, phone, insurance_id)"
                    + " VALUES (?, ?, ?, ?, ?)", ps -> {
                        ps.setLong(1, p.clinicId());
                        ps.setString(2, p.name());
                        ps.setDate(3, java.sql.Date.valueOf(p.dateOfBirth()));
                        ps.setString(4, p.phone() == null ? "" : p.phone());
                        ps.setString(5, p.insuranceId() == null ? "" : p.insuranceId());
                    });
            return p.withId(id);
        }

        @Override
        public Optional<Patient> findById(long id) {
            return db.queryOne("SELECT * FROM patient WHERE id = ?", ps -> ps.setLong(1, id), this::map);
        }

        @Override
        public List<Patient> findByClinic(long clinicId) {
            return db.query("SELECT * FROM patient WHERE clinic_id = ? ORDER BY id",
                    ps -> ps.setLong(1, clinicId), this::map);
        }
    };

    private final SlotDao slots = new SlotDao() {
        private Slot map(ResultSet rs) throws SQLException {
            return new Slot(rs.getLong("id"), rs.getLong("practitioner_id"), dateTime(rs, "starts_at"),
                    dateTime(rs, "ends_at"), rs.getBigDecimal("fee"), SlotStatus.valueOf(rs.getString("status")));
        }

        @Override
        public Slot insert(Slot s) {
            long id = db.insert("INSERT INTO slot (practitioner_id, starts_at, ends_at, fee, status)"
                    + " VALUES (?, ?, ?, ?, ?)", ps -> {
                        ps.setLong(1, s.practitionerId());
                        ps.setTimestamp(2, ts(s.start()));
                        ps.setTimestamp(3, ts(s.end()));
                        ps.setBigDecimal(4, s.fee());
                        ps.setString(5, s.status().name());
                    });
            return s.withId(id);
        }

        @Override
        public void update(Slot s) {
            db.update("UPDATE slot SET practitioner_id = ?, starts_at = ?, ends_at = ?, fee = ?, status = ?"
                    + " WHERE id = ?", ps -> {
                        ps.setLong(1, s.practitionerId());
                        ps.setTimestamp(2, ts(s.start()));
                        ps.setTimestamp(3, ts(s.end()));
                        ps.setBigDecimal(4, s.fee());
                        ps.setString(5, s.status().name());
                        ps.setLong(6, s.id());
                    });
        }

        /** Inside a transaction the row is locked so two receptionists cannot both see it as open. */
        @Override
        public Optional<Slot> findById(long id) {
            String sql = "SELECT * FROM slot WHERE id = ?" + (db.inTransaction() ? " FOR UPDATE" : "");
            return db.queryOne(sql, ps -> ps.setLong(1, id), this::map);
        }

        @Override
        public List<Slot> findByPractitioner(long practitionerId, LocalDateTime from, LocalDateTime to) {
            return db.query("SELECT * FROM slot WHERE practitioner_id = ? AND ends_at > ? AND starts_at < ?"
                    + " ORDER BY starts_at, id", ps -> {
                        ps.setLong(1, practitionerId);
                        ps.setTimestamp(2, ts(from));
                        ps.setTimestamp(3, ts(to));
                    }, this::map);
        }

        @Override
        public List<Slot> findByStatus(SlotStatus status) {
            return db.query("SELECT * FROM slot WHERE status = ? ORDER BY starts_at, id",
                    ps -> ps.setString(1, status.name()), this::map);
        }
    };

    private final LeaveDao leaves = new LeaveDao() {
        private Leave map(ResultSet rs) throws SQLException {
            return new Leave(rs.getLong("id"), rs.getLong("practitioner_id"),
                    rs.getDate("from_date").toLocalDate(), rs.getDate("to_date").toLocalDate(),
                    rs.getString("reason"));
        }

        @Override
        public Leave insert(Leave l) {
            long id = db.insert("INSERT INTO practitioner_leave (practitioner_id, from_date, to_date, reason)"
                    + " VALUES (?, ?, ?, ?)", ps -> {
                        ps.setLong(1, l.practitionerId());
                        ps.setDate(2, java.sql.Date.valueOf(l.from()));
                        ps.setDate(3, java.sql.Date.valueOf(l.to()));
                        ps.setString(4, l.reason() == null ? "" : l.reason());
                    });
            return l.withId(id);
        }

        @Override
        public List<Leave> findByPractitioner(long practitionerId) {
            return db.query("SELECT * FROM practitioner_leave WHERE practitioner_id = ? ORDER BY from_date, id",
                    ps -> ps.setLong(1, practitionerId), this::map);
        }
    };

    private final AppointmentDao appointments = new AppointmentDao() {
        private Appointment map(ResultSet rs) throws SQLException {
            return new Appointment(rs.getLong("id"), rs.getLong("slot_id"), rs.getLong("patient_id"),
                    rs.getLong("clinic_id"), AppointmentStatus.valueOf(rs.getString("status")),
                    rs.getString("notes"), dateTime(rs, "created_at"));
        }

        @Override
        public Appointment insert(Appointment a) {
            try {
                long id = db.insert("INSERT INTO appointment (slot_id, patient_id, clinic_id, status, notes,"
                        + " created_at) VALUES (?, ?, ?, ?, ?, ?)", ps -> {
                            ps.setLong(1, a.slotId());
                            ps.setLong(2, a.patientId());
                            ps.setLong(3, a.clinicId());
                            ps.setString(4, a.status().name());
                            ps.setString(5, a.notes() == null ? "" : a.notes());
                            ps.setTimestamp(6, ts(a.createdAt()));
                        });
                return a.withId(id);
            } catch (DataAccessException e) {
                if (e.isDuplicateKey()) {
                    throw new SlotTakenException();
                }
                throw e;
            }
        }

        @Override
        public void update(Appointment a) {
            try {
                db.update("UPDATE appointment SET slot_id = ?, patient_id = ?, clinic_id = ?, status = ?,"
                        + " notes = ? WHERE id = ?", ps -> {
                            ps.setLong(1, a.slotId());
                            ps.setLong(2, a.patientId());
                            ps.setLong(3, a.clinicId());
                            ps.setString(4, a.status().name());
                            ps.setString(5, a.notes() == null ? "" : a.notes());
                            ps.setLong(6, a.id());
                        });
            } catch (DataAccessException e) {
                if (e.isDuplicateKey()) {
                    throw new SlotTakenException();
                }
                throw e;
            }
        }

        @Override
        public Optional<Appointment> findById(long id) {
            return db.queryOne("SELECT * FROM appointment WHERE id = ?", ps -> ps.setLong(1, id), this::map);
        }

        @Override
        public Optional<Appointment> findActiveBySlot(long slotId) {
            return db.queryOne("SELECT * FROM appointment WHERE slot_id = ? AND status <> 'CANCELLED'",
                    ps -> ps.setLong(1, slotId), this::map);
        }

        @Override
        public List<Appointment> findByClinic(long clinicId) {
            return db.query("SELECT * FROM appointment WHERE clinic_id = ? ORDER BY id",
                    ps -> ps.setLong(1, clinicId), this::map);
        }

        @Override
        public List<Appointment> findAll() {
            return db.query("SELECT * FROM appointment ORDER BY id", ps -> { }, this::map);
        }
    };

    private final PaymentDao payments = new PaymentDao() {
        private Payment map(ResultSet rs) throws SQLException {
            return new Payment(rs.getLong("id"), rs.getLong("appointment_id"),
                    PaymentKind.valueOf(rs.getString("kind")), rs.getBigDecimal("amount"),
                    rs.getString("reference"), dateTime(rs, "paid_at"));
        }

        @Override
        public Payment insert(Payment p) {
            long id = db.insert("INSERT INTO payment (appointment_id, kind, amount, reference, paid_at)"
                    + " VALUES (?, ?, ?, ?, ?)", ps -> {
                        ps.setLong(1, p.appointmentId());
                        ps.setString(2, p.kind().name());
                        ps.setBigDecimal(3, p.amount());
                        ps.setString(4, p.reference() == null ? "" : p.reference());
                        ps.setTimestamp(5, ts(p.paidAt()));
                    });
            return p.withId(id);
        }

        @Override
        public Optional<Payment> findByAppointment(long appointmentId) {
            return db.queryOne("SELECT * FROM payment WHERE appointment_id = ?",
                    ps -> ps.setLong(1, appointmentId), this::map);
        }

        @Override
        public List<Payment> findAll() {
            return db.query("SELECT * FROM payment ORDER BY id", ps -> { }, this::map);
        }
    };

    private final EquipmentDao equipment = new EquipmentDao() {
        private Equipment map(ResultSet rs) throws SQLException {
            return new Equipment(rs.getLong("id"), rs.getLong("clinic_id"), rs.getString("tag"),
                    rs.getString("name"), rs.getString("location"), rs.getBoolean("faulty"));
        }

        @Override
        public Equipment insert(Equipment e) {
            try {
                long id = db.insert("INSERT INTO equipment (clinic_id, tag, name, location, faulty)"
                        + " VALUES (?, ?, ?, ?, ?)", ps -> {
                            ps.setLong(1, e.clinicId());
                            ps.setString(2, e.tag());
                            ps.setString(3, e.name());
                            ps.setString(4, e.location() == null ? "" : e.location());
                            ps.setBoolean(5, e.faulty());
                        });
                return e.withId(id);
            } catch (DataAccessException ex) {
                if (ex.isDuplicateKey()) {
                    throw new BusinessRuleException("That asset tag is already registered.");
                }
                throw ex;
            }
        }

        @Override
        public void update(Equipment e) {
            db.update("UPDATE equipment SET name = ?, location = ?, faulty = ? WHERE id = ?", ps -> {
                ps.setString(1, e.name());
                ps.setString(2, e.location() == null ? "" : e.location());
                ps.setBoolean(3, e.faulty());
                ps.setLong(4, e.id());
            });
        }

        @Override
        public Optional<Equipment> findById(long id) {
            return db.queryOne("SELECT * FROM equipment WHERE id = ?", ps -> ps.setLong(1, id), this::map);
        }

        @Override
        public List<Equipment> findByClinic(long clinicId) {
            return db.query("SELECT * FROM equipment WHERE clinic_id = ? ORDER BY id",
                    ps -> ps.setLong(1, clinicId), this::map);
        }
    };

    private final EquipmentReportDao reports = new EquipmentReportDao() {
        private EquipmentReport map(ResultSet rs) throws SQLException {
            return new EquipmentReport(rs.getLong("id"), rs.getLong("equipment_id"), rs.getLong("clinic_id"),
                    rs.getLong("practitioner_id"), rs.getString("description"), dateTime(rs, "reported_at"),
                    rs.getBoolean("resolved"));
        }

        @Override
        public EquipmentReport insert(EquipmentReport r) {
            long id = db.insert("INSERT INTO equipment_report (equipment_id, clinic_id, practitioner_id,"
                    + " description, reported_at, resolved) VALUES (?, ?, ?, ?, ?, ?)", ps -> {
                        ps.setLong(1, r.equipmentId());
                        ps.setLong(2, r.clinicId());
                        ps.setLong(3, r.practitionerId());
                        ps.setString(4, r.description());
                        ps.setTimestamp(5, ts(r.reportedAt()));
                        ps.setBoolean(6, r.resolved());
                    });
            return r.withId(id);
        }

        @Override
        public void update(EquipmentReport r) {
            db.update("UPDATE equipment_report SET description = ?, resolved = ? WHERE id = ?", ps -> {
                ps.setString(1, r.description());
                ps.setBoolean(2, r.resolved());
                ps.setLong(3, r.id());
            });
        }

        @Override
        public Optional<EquipmentReport> findById(long id) {
            return db.queryOne("SELECT * FROM equipment_report WHERE id = ?", ps -> ps.setLong(1, id), this::map);
        }

        @Override
        public List<EquipmentReport> findByClinic(long clinicId) {
            return db.query("SELECT * FROM equipment_report WHERE clinic_id = ? ORDER BY reported_at DESC, id DESC",
                    ps -> ps.setLong(1, clinicId), this::map);
        }

        @Override
        public List<EquipmentReport> findByPractitioner(long practitionerId) {
            return db.query("SELECT * FROM equipment_report WHERE practitioner_id = ?"
                    + " ORDER BY reported_at DESC, id DESC", ps -> ps.setLong(1, practitionerId), this::map);
        }
    };

    private final NotificationDao notifications = new NotificationDao() {
        private Notification map(ResultSet rs) throws SQLException {
            String role = rs.getString("role");
            return new Notification(rs.getLong("id"), rs.getLong("user_id"), rs.getLong("enterprise_id"),
                    role == null ? null : Role.valueOf(role), rs.getString("title"), rs.getString("message"),
                    rs.getBoolean("urgent"), dateTime(rs, "created_at"), rs.getBoolean("is_read"));
        }

        @Override
        public Notification insert(Notification n) {
            long id = db.insert("INSERT INTO notification (user_id, enterprise_id, role, title, message, urgent,"
                    + " created_at, is_read) VALUES (?, ?, ?, ?, ?, ?, ?, ?)", ps -> {
                        nullableId(ps, 1, n.userId());
                        nullableId(ps, 2, n.enterpriseId());
                        if (n.role() == null) {
                            ps.setNull(3, Types.VARCHAR);
                        } else {
                            ps.setString(3, n.role().name());
                        }
                        ps.setString(4, n.title());
                        ps.setString(5, n.message());
                        ps.setBoolean(6, n.urgent());
                        ps.setTimestamp(7, ts(n.createdAt()));
                        ps.setBoolean(8, n.read());
                    });
            return n.withId(id);
        }

        @Override
        public void update(Notification n) {
            db.update("UPDATE notification SET is_read = ? WHERE id = ?", ps -> {
                ps.setBoolean(1, n.read());
                ps.setLong(2, n.id());
            });
        }

        @Override
        public List<Notification> findAll() {
            return db.query("SELECT * FROM notification ORDER BY created_at DESC, id DESC", ps -> { }, this::map);
        }
    };
}
