package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Patient;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Patient registration and lookup, always limited to the signed-in clinic.
 *
 * @author syedahmed
 * @version 1.0
 */
public class PatientService {

    private final Repositories repos;
    private final Clock clock;

    /**
     * @param repos data access
     * @param clock time source
     */
    public PatientService(Repositories repos, Clock clock) {
        this.repos = repos;
        this.clock = clock;
    }

    /**
     * Registers a patient at the receptionist's clinic.
     *
     * @param actor       signed-in receptionist
     * @param name        full name
     * @param dateOfBirth date of birth, in the past
     * @param phone       contact number
     * @param insuranceId Medicare or insurance id, may be empty
     * @return the saved patient
     */
    public Patient register(User actor, String name, LocalDate dateOfBirth, String phone, String insuranceId) {
        if (actor == null || actor.role() != Role.RECEPTIONIST) {
            throw new BusinessRuleException("Only a Receptionist can register patients.");
        }
        if (name == null || name.trim().length() < 2) {
            throw new BusinessRuleException("Enter the patient's full name.");
        }
        if (dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.now(clock))) {
            throw new BusinessRuleException("Date of birth must be in the past.");
        }
        String digits = phone == null ? "" : phone.replaceAll("[\\s()+-]", "");
        if (!digits.matches("\\d{8,15}")) {
            throw new BusinessRuleException("Enter a phone number with 8 to 15 digits.");
        }
        return repos.patients().insert(new Patient(0, actor.enterpriseId(), name.trim(), dateOfBirth, phone.trim(),
                insuranceId == null ? "" : insuranceId.trim()));
    }

    /**
     * @param actor clinic staff member
     * @return only the actor's own clinic's patients, by name
     */
    public List<Patient> list(User actor) {
        if (actor == null || (actor.role() != Role.RECEPTIONIST && actor.role() != Role.CLINIC_ADMIN)) {
            throw new BusinessRuleException("Only clinic staff can view patients.");
        }
        return repos.patients().findByClinic(actor.enterpriseId()).stream()
                .sorted(Comparator.comparing(Patient::name)).toList();
    }
}
