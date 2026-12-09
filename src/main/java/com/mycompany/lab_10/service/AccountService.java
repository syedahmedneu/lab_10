package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.EnterpriseType;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.util.PasswordHasher;
import java.util.List;

/**
 * Account management: onboarding practitioners and clinics, and clinic receptionist accounts.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AccountService {

    private static final String EMAIL = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";

    private final Repositories repos;

    /**
     * @param repos data access
     */
    public AccountService(Repositories repos) {
        this.repos = repos;
    }

    private static void require(User actor, Role role, String what) {
        if (actor == null || actor.role() != role) {
            throw new BusinessRuleException("Only a " + role.label() + " can " + what + ".");
        }
    }

    private static void validate(String name, String email, String password) {
        if (name == null || name.trim().length() < 2) {
            throw new BusinessRuleException("Enter the full name.");
        }
        if (email == null || !email.trim().matches(EMAIL)) {
            throw new BusinessRuleException("Enter a valid email address.");
        }
        if (password == null || password.length() < 8) {
            throw new BusinessRuleException("The password must have at least 8 characters.");
        }
    }

    /**
     * Onboards a practitioner into the agency.
     *
     * @param actor     signed-in Agency Admin
     * @param name      full name
     * @param specialty specialty
     * @param email     sign-in email
     * @param password  temporary password
     * @return the new practitioner account
     */
    public User onboardPractitioner(User actor, String name, String specialty, String email, String password) {
        require(actor, Role.AGENCY_ADMIN, "onboard practitioners");
        validate(name, email, password);
        if (specialty == null || specialty.isBlank()) {
            throw new BusinessRuleException("Choose a specialty.");
        }
        return repos.users().insert(new User(0, name.trim(), email.trim(), PasswordHasher.hash(password),
                Role.PRACTITIONER, actor.enterpriseId(), true, specialty));
    }

    /**
     * Onboards a partner clinic together with its first Clinic Admin.
     *
     * @param actor      signed-in Agency Admin
     * @param clinicName clinic name
     * @param address    street address
     * @param adminName  Clinic Admin's name
     * @param adminEmail Clinic Admin's email
     * @param password   temporary password
     * @return the new clinic
     */
    public Enterprise onboardClinic(User actor, String clinicName, String address, String adminName,
            String adminEmail, String password) {
        require(actor, Role.AGENCY_ADMIN, "onboard clinics");
        validate(adminName, adminEmail, password);
        if (clinicName == null || clinicName.isBlank()) {
            throw new BusinessRuleException("Enter the clinic name.");
        }
        if (repos.users().findByEmail(adminEmail.trim()).isPresent()) {
            throw new BusinessRuleException("That email address is already in use.");
        }
        return repos.unitOfWork().run(() -> {
            Enterprise clinic = repos.enterprises().insert(new Enterprise(0, clinicName.trim(),
                    EnterpriseType.CLINIC, address == null ? "" : address.trim()));
            repos.users().insert(new User(0, adminName.trim(), adminEmail.trim(), PasswordHasher.hash(password),
                    Role.CLINIC_ADMIN, clinic.id(), true, null));
            return clinic;
        });
    }

    /**
     * Adds a receptionist to the admin's own clinic.
     *
     * @param actor    signed-in Clinic Admin
     * @param name     full name
     * @param email    sign-in email
     * @param password temporary password
     * @return the new account
     */
    public User addReceptionist(User actor, String name, String email, String password) {
        require(actor, Role.CLINIC_ADMIN, "add receptionists");
        validate(name, email, password);
        return repos.users().insert(new User(0, name.trim(), email.trim(), PasswordHasher.hash(password),
                Role.RECEPTIONIST, actor.enterpriseId(), true, null));
    }

    /**
     * Activates or deactivates a receptionist of the admin's own clinic.
     *
     * @param actor  signed-in Clinic Admin
     * @param userId receptionist
     * @param active new state
     */
    public void setReceptionistActive(User actor, long userId, boolean active) {
        require(actor, Role.CLINIC_ADMIN, "manage receptionists");
        User u = repos.users().findById(userId)
                .filter(x -> x.enterpriseId() == actor.enterpriseId() && x.role() == Role.RECEPTIONIST)
                .orElseThrow(() -> new BusinessRuleException("Receptionist not found."));
        repos.users().update(u.withActive(active));
    }

    /**
     * @param actor signed-in Clinic Admin
     * @return receptionists of the admin's own clinic
     */
    public List<User> receptionists(User actor) {
        require(actor, Role.CLINIC_ADMIN, "view receptionists");
        return repos.users().findByEnterprise(actor.enterpriseId()).stream()
                .filter(u -> u.role() == Role.RECEPTIONIST).toList();
    }

    /** @return partner clinics */
    public List<Enterprise> clinics() {
        return repos.enterprises().findByType(EnterpriseType.CLINIC);
    }

    /** @return practitioners */
    public List<User> practitioners() {
        return repos.users().findByRole(Role.PRACTITIONER);
    }
}
