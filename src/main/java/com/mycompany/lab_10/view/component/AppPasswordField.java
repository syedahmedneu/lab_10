package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPasswordField;

/**
 * Rounded password input with a show/hide eye toggle on the right.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AppPasswordField extends JPasswordField {

    private final char defaultEcho;
    private boolean revealed;

    /** Creates the field. */
    public AppPasswordField() {
        defaultEcho = getEchoChar();
        setOpaque(false);
        setFont(Theme.font(Font.PLAIN, 13));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        setSelectionColor(Theme.PRIMARY_CONTAINER);
        setBorder(new FieldBorder(8, 34, 8, 36));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getX() > getWidth() - 34) {
                    revealed = !revealed;
                    setEchoChar(revealed ? (char) 0 : defaultEcho);
                    repaint();
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(e.getX() > getWidth() - 34
                        ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(Math.max(super.getPreferredSize().width, 120), 38);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        Icons.of(Icons.Glyph.EYE, 16, revealed ? Theme.PRIMARY : Theme.TEXT_MUTED)
                .paintIcon(this, g2, getWidth() - 28, (getHeight() - 16) / 2);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawRoundRect(14, getHeight() / 2 - 1, 10, 7, 2, 2);
        g2.drawArc(16, getHeight() / 2 - 7, 6, 8, 0, 180);
        g2.dispose();
        super.paintComponent(g);
    }
}
