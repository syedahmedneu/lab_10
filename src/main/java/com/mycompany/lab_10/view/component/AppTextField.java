package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.Icon;
import javax.swing.JTextField;

/**
 * Rounded text input with placeholder text and optional leading icon.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AppTextField extends JTextField {

    private final String placeholder;
    private Icon leading;

    /**
     * @param placeholder hint shown while empty (may be empty string)
     */
    public AppTextField(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Theme.font(Font.PLAIN, 13));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        setSelectionColor(Theme.PRIMARY_CONTAINER);
        setBorder(new FieldBorder(8, 12, 8, 12));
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
    }

    /**
     * Shows an icon inside the left edge of the field.
     *
     * @param icon icon to draw
     * @return this field
     */
    public AppTextField leadingIcon(Icon icon) {
        this.leading = icon;
        setBorder(new FieldBorder(8, 34, 8, 12));
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 120), 38);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() && isEditable() ? Theme.SURFACE : Theme.SURFACE_ALT);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        if (leading != null) {
            leading.paintIcon(this, g2, 12, (getHeight() - leading.getIconHeight()) / 2);
        }
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            p.setColor(Theme.TEXT_MUTED);
            p.setFont(getFont());
            FontMetrics fm = p.getFontMetrics();
            p.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            p.dispose();
        }
    }
}
