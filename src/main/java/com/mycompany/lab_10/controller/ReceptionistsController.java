package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import java.util.List;

/**
 * Receptionist account management for a Clinic Admin.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ReceptionistsController {

    private final Services services;
    private final User user;

    /**
     * @param services services
     * @param user     signed-in Clinic Admin
     */
    public ReceptionistsController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return rows {name, email, role, status, action} */
    public TableData rows() {
        List<User> list = services.accounts.receptionists(user);
        Object[][] rows = list.stream().map(u -> new Object[] {u.name(), u.email(), "Receptionist",
            u.active() ? "Active" : "Inactive", u.active() ? "Deactivate" : "Reactivate"}).toArray(Object[][]::new);
        return new TableData(rows, list.stream().mapToLong(User::id).toArray());
    }

    /** Adds a receptionist. */
    public void add(String name, String email, String password) {
        services.accounts.addReceptionist(user, name, email, password);
    }

    /** Flips the active flag of a receptionist. */
    public void toggle(long userId) {
        User u = services.repositories.users().findById(userId).orElseThrow();
        services.accounts.setReceptionistActive(user, userId, !u.active());
    }

    /** @return {active, total} receptionist counts */
    public int[] counts() {
        List<User> list = services.accounts.receptionists(user);
        return new int[] {(int) list.stream().filter(User::active).count(), list.size()};
    }
}
