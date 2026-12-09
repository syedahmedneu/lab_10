package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * KPI tile with a caption, a large value and a muted footnote.
 *
 * @author syedahmed
 * @version 1.0
 */
public class StatCard extends Card {

    private final JLabel value;
    private final JLabel note;

    /**
     * @param caption small label at the top
     * @param value   large figure
     * @param note    footnote under the figure
     * @param glyph   icon at the top right, may be {@code null}
     */
    public StatCard(String caption, String value, String note, Glyph glyph) {
        setBorder(Ui.pad(14, 16, 14, 16));
        JPanel top = Ui.transparent(new BorderLayout());
        top.add(Ui.muted(caption), BorderLayout.WEST);
        if (glyph != null) {
            top.add(new JLabel(Icons.of(glyph, 16, Theme.PRIMARY)), BorderLayout.EAST);
        }
        this.value = Ui.label(value, Theme.font(Font.BOLD, 28), Theme.TEXT);
        this.note = Ui.muted(note);
        Box box = Box.createVerticalBox();
        top.setAlignmentX(LEFT_ALIGNMENT);
        this.value.setAlignmentX(LEFT_ALIGNMENT);
        this.note.setAlignmentX(LEFT_ALIGNMENT);
        box.add(top);
        box.add(Box.createVerticalStrut(6));
        box.add(this.value);
        box.add(Box.createVerticalStrut(2));
        box.add(this.note);
        body(wrap(box));
    }

    private static JPanel wrap(Box box) {
        JPanel p = Ui.transparent(new BorderLayout());
        p.add(box, BorderLayout.CENTER);
        return p;
    }

    /**
     * @param text new figure
     */
    public void setValue(String text) {
        value.setText(text);
    }

    /**
     * @param text new footnote
     */
    public void setNote(String text) {
        note.setText(text);
    }
}
