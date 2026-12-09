package com.mycompany.lab_10;

import com.mycompany.lab_10.dao.jdbc.DataAccessException;
import com.mycompany.lab_10.view.auth.LoginFrame;
import com.mycompany.lab_10.view.theme.Theme;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Application entry point for the CareLink practitioner booking platform.
 *
 * @author syedahmed
 * @version 1.0
 */
public class Lab_10 {

    /**
     * Starts the application on the Swing event thread.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                AppContext.services();
            } catch (DataAccessException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "CareLink - database", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new LoginFrame().setVisible(true);
        });
    }
}
