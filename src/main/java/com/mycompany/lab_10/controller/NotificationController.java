package com.mycompany.lab_10.controller;

import com.mycompany.lab_10.model.Notification;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;

/**
 * Feeds the notification bell and dialog.
 *
 * @author syedahmed
 * @version 1.0
 */
public class NotificationController {

    private final Services services;
    private final User user;

    /**
     * @param services services
     * @param user     signed-in user
     */
    public NotificationController(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    /** @return unread items as {title, message, urgent} rows */
    public String[][] unread() {
        return services.notifications.unread(user).stream()
                .map((Notification n) -> new String[] {n.title(), n.message(), String.valueOf(n.urgent())})
                .toArray(String[][]::new);
    }

    /** Marks everything read. */
    public void markAllRead() {
        services.notifications.markAllRead(user);
    }
}
