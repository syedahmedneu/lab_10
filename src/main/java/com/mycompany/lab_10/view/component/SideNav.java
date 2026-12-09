package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Left navigation column: brand, signed-in user card, page links and log out.
 *
 * @author syedahmed
 * @version 1.0
 */
public class SideNav extends JPanel {

    private final Map<String, NavItem> items = new LinkedHashMap<>();
    private final JPanel list = new JPanel();
    private Consumer<String> onSelect = k -> { };

    /**
     * @param userName   signed-in user's name
     * @param roleLabel  role chip text
     * @param enterprise enterprise name
     * @param onLogout   called when Log Out is clicked
     */
    public SideNav(String userName, String roleLabel, String enterprise, Runnable onLogout) {
        super(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.OUTLINE_VARIANT));
        setPreferredSize(new Dimension(240, 100));

        JPanel top = Ui.transparent(new BorderLayout(0, 16));
        top.setBorder(Ui.pad(20, 16, 12, 16));
        top.add(brand(), BorderLayout.NORTH);
        top.add(userCard(userName, roleLabel, enterprise), BorderLayout.CENTER);

        list.setOpaque(false);
        list.setLayout(new javax.swing.BoxLayout(list, javax.swing.BoxLayout.Y_AXIS));
        list.setBorder(Ui.pad(4, 16, 0, 16));

        JPanel north = Ui.transparent(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(list, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        NavItem logout = new NavItem("logout", "Log Out", Glyph.LOGOUT);
        logout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onLogout.run();
            }
        });
        JPanel bottom = Ui.transparent(new BorderLayout());
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.OUTLINE_VARIANT), Ui.pad(10, 16, 14, 16)));
        bottom.add(logout, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private JComponent brand() {
        JPanel p = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.add(new LogoBadge());
        p.add(Ui.label("CareLink", Theme.font(Font.BOLD, 18), Theme.TEXT));
        return p;
    }

    private JComponent userCard(String name, String role, String enterprise) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SURFACE_ALT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(Theme.OUTLINE_VARIANT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(Ui.pad(12, 14, 12, 14));
        Box box = Box.createVerticalBox();
        var n = Ui.label(name, Theme.font(Font.BOLD, 14), Theme.TEXT);
        n.setAlignmentX(LEFT_ALIGNMENT);
        JPanel chipRow = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chipRow.add(Chip.role(role));
        chipRow.setAlignmentX(LEFT_ALIGNMENT);
        var e = Ui.muted(enterprise);
        e.setAlignmentX(LEFT_ALIGNMENT);
        box.add(n);
        box.add(Box.createVerticalStrut(5));
        box.add(chipRow);
        box.add(Box.createVerticalStrut(5));
        box.add(e);
        card.add(box, BorderLayout.CENTER);
        return card;
    }

    /**
     * Adds a navigation link.
     *
     * @param key   page key reported on selection
     * @param label link text
     * @param glyph link icon
     */
    public void addItem(String key, String label, Glyph glyph) {
        NavItem item = new NavItem(key, label, glyph);
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                select(key);
                onSelect.accept(key);
            }
        });
        items.put(key, item);
        if (list.getComponentCount() > 0) {
            list.add(Box.createVerticalStrut(4));
        }
        list.add(item);
    }

    /**
     * Highlights a link.
     *
     * @param key page key
     */
    public void select(String key) {
        items.forEach((k, v) -> v.setSelected(k.equals(key)));
    }

    /**
     * @param handler receives the page key when the user clicks a link
     */
    public void onSelect(Consumer<String> handler) {
        this.onSelect = handler;
    }

    private static final class LogoBadge extends JComponent {

        LogoBadge() {
            setPreferredSize(new Dimension(32, 32));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(0, 0, 32, 32, 8, 8);
            Icons.of(Glyph.PLUS, 18, Color.WHITE).paintIcon(this, g2, 7, 7);
            g2.dispose();
        }
    }

    private static final class NavItem extends JComponent {

        private final String label;
        private final Glyph glyph;
        private boolean selected;
        private boolean hover;

        NavItem(String key, String label, Glyph glyph) {
            this.label = label;
            this.glyph = glyph;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(100, 38);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, 38);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Theme.PRIMARY_CONTAINER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            } else if (hover) {
                g2.setColor(Theme.SURFACE_ALT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            Color fg = selected ? Theme.PRIMARY_DARK : Theme.SECONDARY;
            Icons.of(glyph, 16, fg).paintIcon(this, g2, 12, (getHeight() - 16) / 2);
            g2.setColor(fg);
            g2.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, 38, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
