package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.User;

/**
 * Holds the signed-in user for the running application.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Session {

    private static User current;

    private Session() {
    }

    /** @return the signed-in user, or {@code null} before sign-in */
    public static synchronized User user() {
        return current;
    }

    /** @param user the user who just signed in, or {@code null} on sign-out */
    public static synchronized void set(User user) {
        current = user;
    }
}
