-- CareLink schema for MySQL 8.
-- Run once against an empty database (see config/db.properties.example), or let
-- SchemaInstaller do it from the command line.

CREATE TABLE IF NOT EXISTS enterprise (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(120) NOT NULL,
    type     ENUM('AGENCY', 'CLINIC') NOT NULL,
    address  VARCHAR(255) NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS app_user (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(120) NOT NULL,
    email          VARCHAR(190) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    role           ENUM('AGENCY_ADMIN', 'PRACTITIONER', 'CLINIC_ADMIN', 'RECEPTIONIST') NOT NULL,
    enterprise_id  BIGINT NOT NULL,
    active         BOOLEAN NOT NULL DEFAULT TRUE,
    specialty      VARCHAR(80) NULL,
    CONSTRAINT uq_user_email UNIQUE (email),
    CONSTRAINT fk_user_enterprise FOREIGN KEY (enterprise_id) REFERENCES enterprise (id)
);

CREATE TABLE IF NOT EXISTS patient (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    clinic_id      BIGINT NOT NULL,
    name           VARCHAR(120) NOT NULL,
    date_of_birth  DATE NOT NULL,
    phone          VARCHAR(40) NOT NULL DEFAULT '',
    insurance_id   VARCHAR(60) NOT NULL DEFAULT '',
    CONSTRAINT fk_patient_clinic FOREIGN KEY (clinic_id) REFERENCES enterprise (id)
);

CREATE TABLE IF NOT EXISTS slot (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    practitioner_id  BIGINT NOT NULL,
    starts_at        DATETIME NOT NULL,
    ends_at          DATETIME NOT NULL,
    fee              DECIMAL(10, 2) NOT NULL,
    status           ENUM('DRAFT', 'OPEN', 'BOOKED', 'WITHDRAWN') NOT NULL,
    INDEX idx_slot_practitioner_start (practitioner_id, starts_at),
    INDEX idx_slot_status_start (status, starts_at),
    CONSTRAINT ck_slot_range CHECK (ends_at > starts_at),
    CONSTRAINT fk_slot_practitioner FOREIGN KEY (practitioner_id) REFERENCES app_user (id)
);

CREATE TABLE IF NOT EXISTS practitioner_leave (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    practitioner_id  BIGINT NOT NULL,
    from_date        DATE NOT NULL,
    to_date          DATE NOT NULL,
    reason           VARCHAR(255) NOT NULL DEFAULT '',
    CONSTRAINT ck_leave_range CHECK (to_date >= from_date),
    CONSTRAINT fk_leave_practitioner FOREIGN KEY (practitioner_id) REFERENCES app_user (id)
);

-- A slot may carry only one live (non-cancelled) appointment. The generated column is NULL for
-- cancelled rows, and MySQL ignores NULLs in a unique index, so cancelled history never blocks rebooking.
CREATE TABLE IF NOT EXISTS appointment (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    slot_id         BIGINT NOT NULL,
    patient_id      BIGINT NOT NULL,
    clinic_id       BIGINT NOT NULL,
    status          ENUM('BOOKED', 'COMPLETED', 'CANCELLED', 'NO_SHOW') NOT NULL,
    notes           TEXT NOT NULL,
    created_at      DATETIME NOT NULL,
    active_slot_id  BIGINT GENERATED ALWAYS AS (CASE WHEN status <> 'CANCELLED' THEN slot_id END) STORED,
    CONSTRAINT uq_appointment_active_slot UNIQUE (active_slot_id),
    INDEX idx_appointment_clinic (clinic_id),
    CONSTRAINT fk_appointment_slot FOREIGN KEY (slot_id) REFERENCES slot (id),
    CONSTRAINT fk_appointment_patient FOREIGN KEY (patient_id) REFERENCES patient (id),
    CONSTRAINT fk_appointment_clinic FOREIGN KEY (clinic_id) REFERENCES enterprise (id)
);

CREATE TABLE IF NOT EXISTS payment (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_id  BIGINT NOT NULL,
    kind            ENUM('CARD', 'INSURANCE', 'CASH') NOT NULL,
    amount          DECIMAL(10, 2) NOT NULL,
    reference       VARCHAR(120) NOT NULL DEFAULT '',
    paid_at         DATETIME NOT NULL,
    CONSTRAINT uq_payment_appointment UNIQUE (appointment_id),
    CONSTRAINT fk_payment_appointment FOREIGN KEY (appointment_id) REFERENCES appointment (id)
);

CREATE TABLE IF NOT EXISTS equipment (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    clinic_id  BIGINT NOT NULL,
    tag        VARCHAR(40) NOT NULL,
    name       VARCHAR(120) NOT NULL,
    location   VARCHAR(120) NOT NULL DEFAULT '',
    faulty     BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_equipment_tag UNIQUE (clinic_id, tag),
    CONSTRAINT fk_equipment_clinic FOREIGN KEY (clinic_id) REFERENCES enterprise (id)
);

CREATE TABLE IF NOT EXISTS equipment_report (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    equipment_id     BIGINT NOT NULL,
    clinic_id        BIGINT NOT NULL,
    practitioner_id  BIGINT NOT NULL,
    description      TEXT NOT NULL,
    reported_at      DATETIME NOT NULL,
    resolved         BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_report_clinic (clinic_id),
    INDEX idx_report_practitioner (practitioner_id),
    CONSTRAINT fk_report_equipment FOREIGN KEY (equipment_id) REFERENCES equipment (id),
    CONSTRAINT fk_report_clinic FOREIGN KEY (clinic_id) REFERENCES enterprise (id),
    CONSTRAINT fk_report_practitioner FOREIGN KEY (practitioner_id) REFERENCES app_user (id)
);

-- Addressed either to one user (user_id) or to an enterprise, optionally narrowed to a role.
CREATE TABLE IF NOT EXISTS notification (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT NULL,
    enterprise_id  BIGINT NULL,
    role           ENUM('AGENCY_ADMIN', 'PRACTITIONER', 'CLINIC_ADMIN', 'RECEPTIONIST') NULL,
    title          VARCHAR(160) NOT NULL,
    message        TEXT NOT NULL,
    urgent         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at     DATETIME NOT NULL,
    is_read        BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_notification_created (created_at),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES app_user (id),
    CONSTRAINT fk_notification_enterprise FOREIGN KEY (enterprise_id) REFERENCES enterprise (id)
);
