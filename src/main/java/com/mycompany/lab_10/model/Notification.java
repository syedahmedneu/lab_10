package com.mycompany.lab_10.model;

import java.time.LocalDateTime;

/**
 * In-app message addressed to one user, or to a role within an enterprise.
 *
 * @param id           primary key
 * @param userId       addressed user, or 0 when addressed by role
 * @param enterpriseId addressed enterprise when {@code userId} is 0
 * @param role         addressed role when {@code userId} is 0, {@code null} for everyone
 * @param title        short heading
 * @param message      detail text
 * @param urgent       true if the user must act
 * @param createdAt    creation time
 * @param read         true once dismissed
 * @author syedahmed
 * @version 1.0
 */
public record Notification(long id, long userId, long enterpriseId, Role role, String title, String message,
        boolean urgent, LocalDateTime createdAt, boolean read) {

    /** @return copy marked read */
    public Notification markRead() {
        return new Notification(id, userId, enterpriseId, role, title, message, urgent, createdAt, true);
    }

    /**
     * @param newId assigned key
     * @return copy with the id set
     */
    public Notification withId(long newId) {
        return new Notification(newId, userId, enterpriseId, role, title, message, urgent, createdAt, read);
    }

    /**
     * @param user a user
     * @return true if the notification is addressed to the user
     */
    public boolean isFor(User user) {
        if (userId != 0) {
            return userId == user.id();
        }
        return enterpriseId == user.enterpriseId() && (role == null || role == user.role());
    }
}
