package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Notification;
import java.util.List;

/**
 * Data access for notifications.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface NotificationDao {
    /** @param n notification without id @return saved notification */
    Notification insert(Notification n);

    /** @param n changed notification */
    void update(Notification n);

    /** @return every notification, newest first */
    List<Notification> findAll();
}
