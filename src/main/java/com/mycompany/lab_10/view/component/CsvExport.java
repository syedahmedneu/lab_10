package com.mycompany.lab_10.view.component;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;

/**
 * Lets the user pick a file and saves CSV text to it.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class CsvExport {

    private CsvExport() {
    }

    /**
     * Asks where to save, then writes the file.
     *
     * @param parent      component used to find the owner window
     * @param defaultName suggested file name
     * @param csv         file content
     */
    public static void save(Component parent, String defaultName, String csv) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), csv, StandardCharsets.UTF_8);
            AppDialog.info(SwingUtilities.getWindowAncestor(parent), "Report exported",
                    "Saved to " + chooser.getSelectedFile().getName() + ".");
        } catch (IOException ex) {
            AppDialog.info(SwingUtilities.getWindowAncestor(parent), "Export failed", ex.getMessage());
        }
    }
}
