package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.controller.NotificationController;
import com.mycompany.lab_10.controller.Session;
import com.mycompany.lab_10.view.auth.LoginFrame;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;

/**
 * Base window for every role: sidebar, top bar and a swappable page area.
 *
 * @author syedahmed
 * @version 1.0
 */
public abstract class AppFrame extends JFrame {

    private final SideNav sideNav;
    private final TopBar topBar;
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final Map<String, String> titles = new HashMap<>();
    private final Map<String, String> badges = new HashMap<>();
    private final Map<String, JComponent> bodies = new HashMap<>();
    private NotificationController notifier;

    /**
     * @param windowTitle window caption
     * @param userName    signed-in user's display name
     * @param roleLabel   role chip text
     * @param enterprise  enterprise display name
     * @param searchHint  search placeholder
     */
    protected AppFrame(String windowTitle, String userName, String roleLabel, String enterprise,
            String searchHint) {
        super(windowTitle);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1200, 720));
        setLocationRelativeTo(null);

        sideNav = new SideNav(userName, roleLabel, enterprise, this::logOut);
        topBar = new TopBar(searchHint, this::openNotifications);
        sideNav.onSelect(this::showPage);

        pages.setBackground(Theme.BACKGROUND);
        JPanel right = new JPanel(new BorderLayout());
        right.add(topBar, BorderLayout.NORTH);
        right.add(pages, BorderLayout.CENTER);
        getContentPane().add(sideNav, BorderLayout.WEST);
        getContentPane().add(right, BorderLayout.CENTER);
    }

    /**
     * Registers a page. The first page added becomes the visible one.
     *
     * @param key         unique page key
     * @param navLabel    sidebar link text
     * @param glyph       sidebar icon
     * @param headerTitle title shown in the top bar
     * @param badge       optional green badge beside the title, may be {@code null}
     * @param body        page content
     */
    protected final void addPage(String key, String navLabel, Glyph glyph, String headerTitle, String badge,
            JComponent body) {
        boolean first = titles.isEmpty();
        if (glyph != null) {
            sideNav.addItem(key, navLabel, glyph);
        }
        titles.put(key, headerTitle);
        badges.put(key, badge);
        bodies.put(key, body);
        pages.add(new ScrollablePage(body).wrapped(), key);
        if (first) {
            showPage(key);
        }
    }

    /**
     * Switches the visible page.
     *
     * @param key page key
     */
    public final void showPage(String key) {
        cards.show(pages, key);
        sideNav.select(key);
        topBar.setTitle(titles.get(key));
        topBar.setBadge(badges.get(key));
        if (bodies.get(key) instanceof Refreshable r) {
            r.refresh();
        }
        refreshNotifications();
    }

    /**
     * Connects the bell to a notification source and keeps the counter fresh.
     *
     * @param controller source of the signed-in user's notifications
     */
    protected final void setNotifications(NotificationController controller) {
        this.notifier = controller;
        refreshNotifications();
        javax.swing.Timer t = new javax.swing.Timer(5000, e -> refreshNotifications());
        t.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                t.stop();
            }
        });
    }

    private void refreshNotifications() {
        if (notifier != null) {
            topBar.setUnread(notifier.unread().length);
        }
    }

    private void openNotifications() {
        if (notifier == null) {
            return;
        }
        NotificationsDialog.show(this, notifier.unread(), () -> {
            notifier.markAllRead();
            refreshNotifications();
        });
        refreshNotifications();
    }

    private void logOut() {
        Session.set(null);
        dispose();
        new LoginFrame().setVisible(true);
    }

    /** Scrolling wrapper that keeps content as wide as the window. */
    private static final class ScrollablePage extends JPanel implements javax.swing.Scrollable {

        ScrollablePage(JComponent body) {
            super(new BorderLayout());
            setBackground(Theme.BACKGROUND);
            setBorder(Ui.pad(24, 24, 24, 24));
            add(body, BorderLayout.CENTER);
        }

        JScrollPane wrapped() {
            JScrollPane sp = new JScrollPane(this);
            sp.setBorder(null);
            sp.getViewport().setBackground(Theme.BACKGROUND);
            sp.getVerticalScrollBar().setUnitIncrement(16);
            sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            return sp;
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof javax.swing.JViewport vp && vp.getHeight() > getPreferredSize().height;
        }
    }
}
