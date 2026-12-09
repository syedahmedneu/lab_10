package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Small rounded status pill with an optional leading dot.
 *
 * @author syedahmed
 * @version 1.0
 */
public class Chip extends JComponent {

    private String text;
    private Color fg;
    private Color bg;
    private final boolean dot;

    /**
     * Creates a chip for a status.
     *
     * @param kind the status style
     */
    public Chip(StatusKind kind) {
        this(kind.label(), kind.foreground(), kind.background(), true);
    }

    /**
     * Creates a custom chip.
     *
     * @param text label
     * @param fg   text colour
     * @param bg   background colour
     * @param dot  whether to draw the leading dot
     */
    public Chip(String text, Color fg, Color bg, boolean dot) {
        this.text = text;
        this.fg = fg;
        this.bg = bg;
        this.dot = dot;
        setFont(Theme.font(Font.BOLD, 11));
        setOpaque(false);
    }

    /**
     * Creates the teal role chip used in the sidebar and top bars.
     *
     * @param text label
     * @return the chip
     */
    public static Chip role(String text) {
        return new Chip(text, Theme.PRIMARY_DARK, Theme.PRIMARY_CONTAINER, false);
    }

    /**
     * Changes the displayed status.
     *
     * @param kind new status
     */
    public void setKind(StatusKind kind) {
        this.text = kind.label();
        this.fg = kind.foreground();
        this.bg = kind.background();
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 18 + (dot ? 10 : 0), 22);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.setColor(fg);
        int x = 9;
        if (dot) {
            g2.fillOval(x, getHeight() / 2 - 3, 6, 6);
            x += 10;
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
