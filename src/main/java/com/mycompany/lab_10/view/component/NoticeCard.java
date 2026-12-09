package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tinted notification row with a title, a description and a status chip.
 *
 * @author syedahmed
 * @version 1.0
 */
public class NoticeCard extends JPanel {

    private final Color fill;
    private final Color line;

    /**
     * @param title  bold heading
     * @param text   description (wrapped over two lines using HTML)
     * @param chip   status chip shown at the top right
     * @param warn   amber style when {@code true}, neutral when {@code false}
     */
    public NoticeCard(String title, String text, JComponent chip, boolean warn) {
        super(new BorderLayout(12, 0));
        fill = warn ? Theme.WARNING_SOFT : Theme.SURFACE_ALT;
        line = warn ? new Color(0xFDE68A) : Theme.OUTLINE_VARIANT;
        setOpaque(false);
        setBorder(Ui.pad(12, 14, 12, 14));
        Box box = Box.createVerticalBox();
        JLabel t = Ui.label(title, Theme.font(Font.BOLD, 13), Theme.TEXT);
        JLabel d = Ui.muted("<html><body style='width:260px'>" + text + "</body></html>");
        t.setAlignmentX(LEFT_ALIGNMENT);
        d.setAlignmentX(LEFT_ALIGNMENT);
        box.add(t);
        box.add(Box.createVerticalStrut(3));
        box.add(d);
        add(box, BorderLayout.CENTER);
        JPanel east = Ui.transparent(new BorderLayout());
        east.add(chip, BorderLayout.NORTH);
        add(east, BorderLayout.EAST);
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
