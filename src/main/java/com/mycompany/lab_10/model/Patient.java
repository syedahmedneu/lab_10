package com.mycompany.lab_10.model;

import java.time.LocalDate;

/**
 * A patient registered at one clinic. Patients never sign in.
 *
 * @param id          primary key
 * @param clinicId    owning clinic
 * @param name        full name
 * @param dateOfBirth date of birth
 * @param phone       contact number
 * @param insuranceId Medicare or insurance id, may be empty
 * @author syedahmed
 * @version 1.0
 */
public record Patient(long id, long clinicId, String name, LocalDate dateOfBirth, String phone,
        String insuranceId) {

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public Patient withId(long newId) {
        return new Patient(newId, clinicId, name, dateOfBirth, phone, insuranceId);
    }
}
