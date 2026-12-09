package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Horizontal proportion bar used for per-clinic and per-method breakdowns.
 *
 * @author syedahmed
 * @version 1.0
 */
public class MeterBar extends JComponent {

    private final double fraction;
    private final Color color;

    /**
     * @param fraction filled share between 0 and 1
     * @param color    fill colour
     */
    public MeterBar(double fraction, Color color) {
        this.fraction = Math.max(0, Math.min(1, fraction));
        this.color = color;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, 24);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.OUTLINE_VARIANT.brighter());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
        g2.setColor(color);
        g2.fillRoundRect(0, 0, (int) Math.round(getWidth() * fraction), getHeight(), 6, 6);
        g2.dispose();
    }

    /**
     * Builds a captioned row: label on the left, figure on the right, bar underneath.
     *
     * @param left     caption
     * @param right    figure text
     * @param fraction filled share
     * @param color    fill colour
     * @return the row component
     */
    public static javax.swing.JPanel row(String left, String right, double fraction, Color color) {
        javax.swing.JPanel head = Ui.transparent(new java.awt.BorderLayout());
        head.add(Ui.body(left), java.awt.BorderLayout.WEST);
        head.add(Ui.mono(right), java.awt.BorderLayout.EAST);
        javax.swing.JPanel p = Ui.transparent(new java.awt.BorderLayout(0, 6));
        p.add(head, java.awt.BorderLayout.NORTH);
        p.add(new MeterBar(fraction, color), java.awt.BorderLayout.CENTER);
        return p;
    }
}
