package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Dismissible alert strip shown above a screen's content.
 *
 * @author syedahmed
 * @version 1.0
 */
public class Banner extends JPanel {

    private final Color fill;
    private final Color line;
    private final JLabel titleLabel;
    private final JLabel messageLabel;

    /**
     * @param title   bold heading
     * @param message detail text
     * @param error   {@code true} for the red error style, {@code false} for amber warning
     */
    public Banner(String title, String message, boolean error) {
        super(new BorderLayout(12, 0));
        Color accent = error ? Theme.ERROR : Theme.WARNING;
        fill = error ? Theme.ERROR_CONTAINER : Theme.WARNING_SOFT;
        line = error ? Theme.ERROR : Theme.WARNING_BORDER;
        setOpaque(false);
        setBorder(Ui.pad(12, 14, 12, 14));
        add(new JLabel(Icons.of(Glyph.ALERT, 18, accent)), BorderLayout.WEST);
        Box text = Box.createVerticalBox();
        JLabel t = Ui.label(title, Theme.font(Font.BOLD, 13), accent);
        JLabel m = Ui.label(message, Theme.font(Font.PLAIN, 13), accent);
        t.setAlignmentX(LEFT_ALIGNMENT);
        m.setAlignmentX(LEFT_ALIGNMENT);
        titleLabel = t;
        messageLabel = m;
        text.add(t);
        text.add(Box.createVerticalStrut(2));
        text.add(m);
        add(text, BorderLayout.CENTER);
        JLabel dismiss = Ui.label("Dismiss", Theme.font(Font.BOLD, 12), accent);
        dismiss.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dismiss.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                setVisible(false);
                if (getParent() != null) {
                    getParent().revalidate();
                    getParent().repaint();
                }
            }
        });
        add(dismiss, BorderLayout.EAST);
    }

    /**
     * Replaces the text and shows the banner.
     *
     * @param title   new heading
     * @param message new detail text
     */
    public void showMessage(String title, String message) {
        titleLabel.setText(title);
        messageLabel.setText(message);
        setVisible(true);
        if (getParent() != null) {
            getParent().revalidate();
            getParent().repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        g2.setColor(line);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        g2.dispose();
    }
}
