package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.EnterpriseType;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.util.PasswordHasher;
import java.util.ArrayList;
import java.util.List;

/**
 * Signs users in against the enterprise they choose.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AuthService {

    private final Repositories repos;

    /**
     * @param repos data access
     */
    public AuthService(Repositories repos) {
        this.repos = repos;
    }

    /** @return the agency followed by every clinic, for the sign-in drop-down */
    public List<Enterprise> enterprises() {
        List<Enterprise> all = new ArrayList<>(repos.enterprises().findByType(EnterpriseType.AGENCY));
        all.addAll(repos.enterprises().findByType(EnterpriseType.CLINIC));
        return all;
    }

    /**
     * Checks credentials.
     *
     * @param enterpriseId enterprise chosen on the sign-in screen
     * @param email        work email
     * @param password     clear-text password
     * @return the signed-in user
     * @throws BusinessRuleException on any failure; the message never says which part was wrong
     */
    public User login(long enterpriseId, String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new BusinessRuleException("Enter your work email and password to continue.");
        }
        User user = repos.users().findByEmail(email.trim()).orElse(null);
        if (user == null || user.enterpriseId() != enterpriseId
                || !PasswordHasher.matches(password, user.passwordHash())) {
            throw new BusinessRuleException("Incorrect email or password for this enterprise.");
        }
        if (!user.active()) {
            throw new BusinessRuleException("This account has been deactivated. Contact your administrator.");
        }
        return user;
    }
}
