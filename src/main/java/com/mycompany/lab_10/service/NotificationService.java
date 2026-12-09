package com.mycompany.lab_10.service;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.model.Notification;
import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Creates and reads in-app notifications.
 *
 * @author syedahmed
 * @version 1.0
 */
public class NotificationService {

    private final Repositories repos;
    private final Clock clock;

    /**
     * @param repos data access
     * @param clock time source
     */
    public NotificationService(Repositories repos, Clock clock) {
        this.repos = repos;
        this.clock = clock;
    }

    /**
     * Notifies everyone with a role inside an enterprise.
     *
     * @param enterpriseId enterprise
     * @param role         role to notify
     * @param title        heading
     * @param message      detail
     * @param urgent       needs action
     */
    public void toRole(long enterpriseId, Role role, String title, String message, boolean urgent) {
        repos.notifications().insert(new Notification(0, 0, enterpriseId, role, title, message, urgent,
                LocalDateTime.now(clock), false));
    }

    /**
     * Notifies one user.
     *
     * @param userId  user
     * @param title   heading
     * @param message detail
     * @param urgent  needs action
     */
    public void toUser(long userId, String title, String message, boolean urgent) {
        repos.notifications().insert(new Notification(0, userId, 0, null, title, message, urgent,
                LocalDateTime.now(clock), false));
    }

    /**
     * @param user a user
     * @return the user's unread notifications, newest first
     */
    public List<Notification> unread(User user) {
        return repos.notifications().findAll().stream().filter(n -> !n.read() && n.isFor(user)).toList();
    }

    /**
     * Marks the user's notifications as read.
     *
     * @param user a user
     */
    public void markAllRead(User user) {
        unread(user).forEach(n -> repos.notifications().update(n.markRead()));
    }
}
