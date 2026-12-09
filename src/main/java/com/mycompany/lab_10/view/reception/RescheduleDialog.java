package com.mycompany.lab_10.view.reception;

import com.mycompany.lab_10.controller.AppointmentsController;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.Window;

/**
 * Dialog for moving an appointment to another open slot; the original slot reopens for all clinics.
 *
 * @author syedahmed
 * @version 1.0
 */
public class RescheduleDialog extends AppDialog {

    /**
     * @param owner      parent window
     * @param controller appointments controller
     * @param row        selected row
     */
    public RescheduleDialog(Window owner, AppointmentsController controller, int row) {
        super(owner, "Reschedule " + controller.code(row), "Moving " + controller.patient(row)
                + ". The original slot reopens for every clinic.", 520);
        String[] options = controller.slotOptions(row);
        AppComboBox<String> slot = new AppComboBox<>(options);
        setBody(Ui.stack(12, Ui.labelled("New slot (same specialty)", slot)));
        addCancel();
        AppButton ok = new AppButton("Confirm Reschedule", AppButton.Kind.PRIMARY);
        ok.addActionListener(e -> {
            if (AppDialog.attempt(this, () -> controller.reschedule(row, slot.getSelectedIndex()))) {
                dispose();
            }
        });
        getFooterPanel().add(ok);
    }
}
