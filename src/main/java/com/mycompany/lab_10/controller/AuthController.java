package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.AppContext;
import com.mycompany.lab_10.dao.memory.SampleData;
import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import java.util.List;

/**
 * Handles the sign-in screen.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AuthController {

    /** Demo shortcut for one role. */
    public record QuickFill(String enterprise, String email, String password) { }

    private final Services services;
    private final List<Enterprise> enterprises;

    /** Creates a controller on the shared services. */
    public AuthController() {
        this(AppContext.services());
    }

    /** @param services services to use */
    public AuthController(Services services) {
        this.services = services;
        this.enterprises = services.auth.enterprises();
    }

    /** @return enterprise names for the drop-down, agency first */
    public String[] enterpriseNames() {
        return enterprises.stream().map(Enterprise::name).toArray(String[]::new);
    }

    /**
     * @param role role to prefill
     * @return enterprise, email and password for the demo account of that role
     */
    public QuickFill quickFill(Role role) {
        String email = switch (role) {
            case AGENCY_ADMIN -> SampleData.AGENCY_ADMIN_EMAIL;
            case PRACTITIONER -> SampleData.PRACTITIONER_EMAIL;
            case CLINIC_ADMIN -> SampleData.CLINIC_ADMIN_EMAIL;
            case RECEPTIONIST -> SampleData.RECEPTIONIST_EMAIL;
        };
        User u = services.repositories.users().findByEmail(email).orElseThrow();
        String name = enterprises.stream().filter(e -> e.id() == u.enterpriseId()).findFirst().orElseThrow().name();
        return new QuickFill(name, email, SampleData.PASSWORD);
    }

    /**
     * Signs in and remembers the user for the session.
     *
     * @param enterpriseIndex selected drop-down index
     * @param email           email text
     * @param password        password text
     * @return the signed-in user
     */
    public User signIn(int enterpriseIndex, String email, char[] password) {
        User u = services.auth.login(enterprises.get(enterpriseIndex).id(), email, new String(password));
        Session.set(u);
        return u;
    }

    /** @return the clinic or agency name for a user */
    public String enterpriseName(User u) {
        return enterprises.stream().filter(e -> e.id() == u.enterpriseId()).findFirst().map(Enterprise::name)
                .orElse("");
    }
}
