package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * White rounded container with a hairline border, optionally with a title header.
 *
 * @author syedahmed
 * @version 1.0
 */
public class Card extends JPanel {

    private static final int ARC = 12;

    /** Creates a plain card; add content and set your own padding. */
    public Card() {
        super(new BorderLayout());
        setOpaque(false);
    }

    /**
     * Creates a card with a header.
     *
     * @param title    heading text
     * @param subtitle optional muted sub-heading, may be {@code null}
     * @param trailing optional component aligned right in the header, may be {@code null}
     */
    public Card(String title, String subtitle, JComponent trailing) {
        this();
        JPanel header = Ui.transparent(new BorderLayout());
        header.setBorder(Ui.pad(14, 18, 14, 18));
        Box left = Box.createVerticalBox();
        var t = Ui.heading(title);
        t.setAlignmentX(LEFT_ALIGNMENT);
        left.add(t);
        if (subtitle != null) {
            left.add(Box.createVerticalStrut(2));
            var s = Ui.muted(subtitle);
            s.setAlignmentX(LEFT_ALIGNMENT);
            left.add(s);
        }
        header.add(left, BorderLayout.CENTER);
        if (trailing != null) {
            JPanel east = Ui.transparent(new BorderLayout());
            east.add(trailing, BorderLayout.NORTH);
            header.add(east, BorderLayout.EAST);
        }
        add(header, BorderLayout.NORTH);
    }

    private int fixedWidth = -1;

    /**
     * Pins the card's preferred width while letting its height follow the content.
     *
     * @param width width in pixels
     * @return this card
     */
    public Card width(int width) {
        this.fixedWidth = width;
        return this;
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        java.awt.Dimension d = super.getPreferredSize();
        return fixedWidth > 0 ? new java.awt.Dimension(fixedWidth, d.height) : d;
    }

    /**
     * Sets the card body.
     *
     * @param body content component
     * @return this card
     */
    public Card body(JComponent body) {
        add(body, BorderLayout.CENTER);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        g2.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), ARC, ARC));
        super.paintChildren(g2);
        g2.dispose();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.OUTLINE_VARIANT);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        g2.dispose();
    }
}
