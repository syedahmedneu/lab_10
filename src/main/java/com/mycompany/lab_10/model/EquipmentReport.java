package com.mycompany.lab_10.model;

import java.time.LocalDateTime;

/**
 * A fault reported by a visiting practitioner; it goes to the clinic's Clinic Admin.
 *
 * @param id             primary key
 * @param equipmentId    faulty equipment
 * @param clinicId       clinic that owns the equipment
 * @param practitionerId who reported it
 * @param description    what is wrong
 * @param reportedAt     report time
 * @param resolved       true once the Clinic Admin resolved it
 * @author syedahmed
 * @version 1.0
 */
public record EquipmentReport(long id, long equipmentId, long clinicId, long practitionerId,
        String description, LocalDateTime reportedAt, boolean resolved) {

    /** @return copy marked resolved */
    public EquipmentReport resolve() {
        return new EquipmentReport(id, equipmentId, clinicId, practitionerId, description, reportedAt, true);
    }

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public EquipmentReport withId(long newId) {
        return new EquipmentReport(newId, equipmentId, clinicId, practitionerId, description, reportedAt, resolved);
    }

    /** @return display code such as FR-0412 */
    public String code() {
        return String.format("FR-%04d", 400 + id);
    }
}
