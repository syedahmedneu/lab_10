package com.mycompany.lab_10.view.component;

import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 * Modal dialog shell: title, subtitle, body and a right-aligned action row.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AppDialog extends JDialog {

    private final int width;
    private final JPanel holder = new JPanel(new BorderLayout());
    private final JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

    /**
     * @param owner    parent window
     * @param title    dialog heading
     * @param subtitle muted explanation, may be {@code null}
     * @param width    content width in pixels
     */
    public AppDialog(Window owner, String title, String subtitle, int width) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.width = width;
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.SURFACE);
        JPanel header = Ui.transparent(new BorderLayout(0, 4));
        header.setBorder(Ui.pad(22, 24, 6, 24));
        header.add(Ui.label(title, Theme.font(Font.BOLD, 18), Theme.TEXT), BorderLayout.NORTH);
        if (subtitle != null) {
            header.add(Ui.muted("<html><body style='width:" + (width - 60) + "px'>" + subtitle + "</body></html>"),
                    BorderLayout.CENTER);
        }
        root.add(header, BorderLayout.NORTH);
        holder.setOpaque(false);
        holder.setBorder(Ui.pad(12, 24, 16, 24));
        root.add(holder, BorderLayout.CENTER);
        footer.setBackground(Theme.SURFACE_ALT);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.OUTLINE_VARIANT), Ui.pad(12, 14, 12, 14)));
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * @param body the dialog content
     */
    public void setBody(JComponent body) {
        holder.removeAll();
        holder.add(body, BorderLayout.CENTER);
    }

    /**
     * Adds an action button that runs the handler and then closes the dialog.
     *
     * @param text    label
     * @param kind    button style
     * @param handler action to run, may be {@code null}
     * @return the created button
     */
    public AppButton addAction(String text, AppButton.Kind kind, Runnable handler) {
        AppButton b = new AppButton(text, kind);
        b.addActionListener(e -> {
            if (handler != null) {
                handler.run();
            }
            dispose();
        });
        footer.add(b);
        return b;
    }

    /** @return the action row, for buttons that must stay open on failure */
    public JPanel getFooterPanel() {
        return footer;
    }

    /** Adds a Cancel button that closes the dialog. */
    public void addCancel() {
        addAction("Cancel", AppButton.Kind.SECONDARY, null);
    }

    /** Sizes, centres and shows the dialog. */
    public void open() {
        JComponent body = (JComponent) holder.getComponent(0);
        holder.setPreferredSize(new Dimension(width, body.getPreferredSize().height + 28));
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    /**
     * Shows a yes/no confirmation.
     *
     * @param owner       parent window
     * @param title       heading
     * @param message     explanation
     * @param confirmText label of the confirm button
     * @param destructive use the red button style
     * @return {@code true} if the user confirmed
     */
    public static boolean confirm(Window owner, String title, String message, String confirmText,
            boolean destructive) {
        boolean[] result = {false};
        AppDialog d = new AppDialog(owner, title, message, 400);
        d.setBody(Ui.transparent(new BorderLayout()));
        d.addCancel();
        d.addAction(confirmText, destructive ? AppButton.Kind.DESTRUCTIVE : AppButton.Kind.PRIMARY,
                () -> result[0] = true);
        d.open();
        return result[0];
    }

    /**
     * Runs an action and shows any business-rule error in a dialog instead of letting it escape.
     *
     * @param owner  parent window
     * @param action the action to run
     * @return true if the action completed without error
     */
    public static boolean attempt(Window owner, Runnable action) {
        try {
            action.run();
            return true;
        } catch (com.mycompany.lab_10.service.BusinessRuleException ex) {
            info(owner, "Cannot complete this action", ex.getMessage());
        } catch (RuntimeException ex) {
            info(owner, "Something went wrong", "An unexpected error occurred: " + ex.getMessage());
        }
        return false;
    }

    /**
     * Shows an information message with a single OK button.
     *
     * @param owner   parent window
     * @param title   heading
     * @param message text
     */
    public static void info(Window owner, String title, String message) {
        AppDialog d = new AppDialog(owner, title, message, 400);
        d.setBody(Ui.transparent(new BorderLayout()));
        d.addAction("OK", AppButton.Kind.PRIMARY, null);
        d.open();
    }
}
