package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.border.AbstractBorder;

/**
 * Rounded one-pixel border for inputs that turns teal while focused.
 *
 * @author syedahmed
 * @version 1.0
 */
public class FieldBorder extends AbstractBorder {

    private final Insets insets;

    /**
     * @param top    top padding
     * @param left   left padding
     * @param bottom bottom padding
     * @param right  right padding
     */
    public FieldBorder(int top, int left, int bottom, int right) {
        this.insets = new Insets(top, left, bottom, right);
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean focus = c.hasFocus() || (c instanceof javax.swing.JComboBox<?> cb && cb.isPopupVisible());
        g2.setColor(focus ? Theme.PRIMARY : Theme.OUTLINE);
        g2.drawRoundRect(x, y, w - 1, h - 1, 8, 8);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return (Insets) insets.clone();
    }
}
