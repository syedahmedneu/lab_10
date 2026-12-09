package com.mycompany.lab_10.model;

/**
 * An account that can sign in. Practitioners carry a specialty; other roles leave it {@code null}.
 *
 * @param id           primary key
 * @param name         full name
 * @param email        unique sign-in email
 * @param passwordHash salted password hash
 * @param role         the user's role
 * @param enterpriseId owning enterprise
 * @param active       whether the account may sign in
 * @param specialty    practitioner specialty, otherwise {@code null}
 * @author syedahmed
 * @version 1.0
 */
public record User(long id, String name, String email, String passwordHash, Role role, long enterpriseId,
        boolean active, String specialty) {

    /**
     * @param value new active flag
     * @return copy with the flag changed
     */
    public User withActive(boolean value) {
        return new User(id, name, email, passwordHash, role, enterpriseId, value, specialty);
    }

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public User withId(long newId) {
        return new User(newId, name, email, passwordHash, role, enterpriseId, active, specialty);
    }
}
