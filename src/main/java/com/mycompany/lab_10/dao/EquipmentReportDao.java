package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.EquipmentReport;
import java.util.List;
import java.util.Optional;

/**
 * Data access for equipment fault reports.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface EquipmentReportDao {
    /** @param r report without id @return saved report */
    EquipmentReport insert(EquipmentReport r);

    /** @param r changed report */
    void update(EquipmentReport r);

    /** @param id key @return the report if present */
    Optional<EquipmentReport> findById(long id);

    /** @param clinicId clinic @return reports for that clinic, newest first */
    List<EquipmentReport> findByClinic(long clinicId);

    /** @param practitionerId reporter @return reports made by that practitioner, newest first */
    List<EquipmentReport> findByPractitioner(long practitionerId);
}
