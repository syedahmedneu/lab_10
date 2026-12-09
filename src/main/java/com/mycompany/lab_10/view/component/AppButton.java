package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JButton;

/**
 * Flat, rounded button in the CareLink style.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AppButton extends JButton {

    /** Visual variants. */
    public enum Kind { PRIMARY, SECONDARY, DESTRUCTIVE, WARNING, LINK }

    private final Kind kind;
    private Glyph glyph;
    private boolean small;

    /**
     * Creates a button.
     *
     * @param text label
     * @param kind visual variant
     */
    public AppButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(Theme.font(Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Adds a leading icon.
     *
     * @param glyph icon shape
     * @return this button
     */
    public AppButton icon(Glyph glyph) {
        this.glyph = glyph;
        return this;
    }

    /**
     * Switches to the compact size used inside tables.
     *
     * @return this button
     */
    public AppButton small() {
        this.small = true;
        setFont(Theme.font(Font.BOLD, 12));
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(getText()) + (small ? 24 : 32) + (glyph != null ? 22 : 0);
        return new Dimension(w, small ? 28 : 36);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean on = isEnabled();
        boolean hot = on && (getModel().isRollover() || getModel().isPressed());
        Color bg = null;
        Color fg;
        Color border = null;
        switch (kind) {
            case PRIMARY -> {
                bg = !on ? Theme.PRIMARY_DISABLED : hot ? Theme.PRIMARY_HOVER : Theme.PRIMARY;
                fg = Color.WHITE;
            }
            case DESTRUCTIVE -> {
                bg = !on ? new Color(0xE5A3A3) : hot ? Theme.ERROR_HOVER : Theme.ERROR;
                fg = Color.WHITE;
            }
            case WARNING -> {
                bg = hot ? Theme.WARNING_SOFT : Theme.SURFACE;
                border = Theme.OUTLINE;
                fg = on ? Theme.WARNING : Theme.TEXT_MUTED;
            }
            case LINK -> {
                fg = on ? (hot ? Theme.PRIMARY_HOVER : Theme.PRIMARY) : Theme.TEXT_MUTED;
            }
            default -> {
                bg = hot ? Theme.SURFACE_ALT : Theme.SURFACE;
                border = Theme.OUTLINE;
                fg = on ? Theme.TEXT : Theme.TEXT_MUTED;
            }
        }
        int w = getWidth();
        int h = getHeight();
        if (bg != null) {
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, 8, 8);
        }
        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(getText());
        int iconW = glyph != null ? 22 : 0;
        int x = (w - textW - iconW) / 2;
        g2.setColor(fg);
        if (glyph != null) {
            Icon icon = Icons.of(glyph, 14, fg);
            icon.paintIcon(this, g2, x, (h - 14) / 2);
            x += 22;
        }
        g2.drawString(getText(), x, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
