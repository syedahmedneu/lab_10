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
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Header strip with the page title, optional live badge, search box and notification bell.
 *
 * @author syedahmed
 * @version 1.0
 */
public class TopBar extends JPanel {

    private final JLabel title = Ui.label("", Theme.font(Font.BOLD, 18), Theme.TEXT);
    private final JPanel badgeHolder = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final Bell bell = new Bell();

    /**
     * @param searchHint placeholder text for the search field
     * @param onBell     called when the bell is clicked
     */
    public TopBar(String searchHint, Runnable onBell) {
        super(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT), Ui.pad(0, 24, 0, 24)));
        setPreferredSize(new Dimension(100, 60));

        JPanel left = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 12, 17));
        left.add(title);
        left.add(badgeHolder);
        add(left, BorderLayout.WEST);

        AppTextField search = new AppTextField(searchHint).leadingIcon(Icons.of(Glyph.SEARCH, 14, Theme.TEXT_MUTED));
        search.setPreferredSize(new Dimension(250, 36));
        bell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onBell.run();
            }
        });
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        right.add(search);
        right.add(bell);
        add(right, BorderLayout.EAST);
    }

    /**
     * @param text page heading
     */
    public void setTitle(String text) {
        title.setText(text);
    }

    /**
     * @param text green badge next to the title, or {@code null} for none
     */
    public void setBadge(String text) {
        badgeHolder.removeAll();
        if (text != null) {
            badgeHolder.add(new Chip(text, Theme.SUCCESS, Theme.SUCCESS_CONTAINER, true));
        }
        badgeHolder.revalidate();
        badgeHolder.repaint();
    }

    /**
     * @param count unread notifications shown on the bell
     */
    public void setUnread(int count) {
        bell.count = count;
        bell.repaint();
    }

    private static final class Bell extends JComponent {

        private int count;

        Bell() {
            setPreferredSize(new Dimension(38, 36));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.OUTLINE);
            g2.drawRoundRect(0, 0, 35, 35, 8, 8);
            Icons.of(Glyph.BELL, 18, Theme.SECONDARY).paintIcon(this, g2, 9, 9);
            if (count > 0) {
                g2.setColor(Theme.ERROR);
                g2.fillOval(23, 0, 15, 15);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 9));
                FontMetrics fm = g2.getFontMetrics();
                String s = String.valueOf(count);
                g2.drawString(s, 23 + (15 - fm.stringWidth(s)) / 2, 11);
            }
            g2.dispose();
        }
    }
}
