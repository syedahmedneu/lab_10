package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.view.component.Chip;
import com.mycompany.lab_10.view.component.Icons;
import com.mycompany.lab_10.view.component.StatusKind;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * One slot (or leave block) in the weekly schedule grid.
 *
 * @author syedahmed
 * @version 1.0
 */
final class SlotTile extends JPanel {

    private final Color fill;
    private final Color line;

    private SlotTile(Color fill, Color line) {
        super(new BorderLayout(0, 4));
        this.fill = fill;
        this.line = line;
        setOpaque(false);
        setBorder(Ui.pad(8, 10, 8, 10));
    }

    static SlotTile slot(String time, StatusKind status, String where) {
        SlotTile t = new SlotTile(Theme.SURFACE_ALT, Theme.OUTLINE_VARIANT);
        JPanel head = Ui.transparent(new BorderLayout());
        head.add(Ui.label(time, Theme.mono(Font.PLAIN, 12), Theme.TEXT), BorderLayout.WEST);
        head.add(new Chip(status.label(), status.foreground(), status.background(), false), BorderLayout.EAST);
        t.add(head, BorderLayout.NORTH);
        t.add(Ui.muted(where), BorderLayout.CENTER);
        return t;
    }

    static SlotTile leave(String title, String detail) {
        SlotTile t = new SlotTile(Theme.WARNING_SOFT, Theme.WARNING_BORDER);
        JPanel head = Ui.transparent(new BorderLayout());
        head.add(Ui.label(title, Theme.font(Font.PLAIN, 12), Theme.WARNING), BorderLayout.WEST);
        head.add(new JLabel(Icons.of(Icons.Glyph.CALENDAR, 14, Theme.WARNING)), BorderLayout.EAST);
        t.add(head, BorderLayout.NORTH);
        t.add(Ui.label(detail, Theme.font(Font.PLAIN, 12), Theme.WARNING), BorderLayout.CENTER);
        return t;
    }

    @Override
    public java.awt.Dimension getMaximumSize() {
        return new java.awt.Dimension(Integer.MAX_VALUE, getPreferredSize().height);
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
