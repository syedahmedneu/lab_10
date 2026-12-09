package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Patient;
import java.util.List;
import java.util.Optional;

/**
 * Data access for patients.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface PatientDao {
    /** @param p patient without id @return saved patient */
    Patient insert(Patient p);

    /** @param id key @return the patient if present */
    Optional<Patient> findById(long id);

    /** @param clinicId clinic @return that clinic's patients */
    List<Patient> findByClinic(long clinicId);
}
