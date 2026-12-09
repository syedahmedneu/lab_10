package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Window;
import javax.swing.JComponent;

/**
 * Lists in-app notifications for the signed-in user.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class NotificationsDialog {

    private NotificationsDialog() {
    }

    /**
     * Shows the notification list.
     *
     * @param owner parent window
     * @param items rows of {title, message, urgent("true"/"false")}
     * @param onMarkRead called when the user marks everything as read
     */
    public static void show(Window owner, String[][] items, Runnable onMarkRead) {
        AppDialog d = new AppDialog(owner, "Notifications", items.length == 0 ? "You are all caught up." : items.length + " unread", 460);
        JComponent[] cards = new JComponent[items.length];
        for (int i = 0; i < items.length; i++) {
            boolean urgent = Boolean.parseBoolean(items[i][2]);
            Chip chip = urgent ? new Chip(StatusKind.ACTION_NEEDED) : new Chip("New", Theme.BOOKED,
                    Theme.BOOKED_CONTAINER, false);
            cards[i] = new NoticeCard(items[i][0], items[i][1], chip, urgent);
        }
        d.setBody(Ui.stack(10, cards));
        d.addAction("Mark all as read", AppButton.Kind.SECONDARY, onMarkRead);
        d.addAction("Close", AppButton.Kind.PRIMARY, null);
        d.open();
    }
}
