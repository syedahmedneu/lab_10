package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.ScheduleController;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.Window;

/**
 * Dialog for generating a run of draft slots for one practitioner.
 *
 * @author syedahmed
 * @version 1.0
 */
public class CreateSlotsDialog extends AppDialog {

    /**
     * @param owner        parent window
     * @param controller   schedule controller
     * @param practitioner selected practitioner index
     * @param weekText     week shown in the builder, used for the default date
     */
    public CreateSlotsDialog(Window owner, ScheduleController controller, int practitioner, String weekText) {
        super(owner, "Create Slots", "Creates draft slots. Overlaps and leave days are rejected; use Publish Live "
                + "to show them to clinics.", 460);
        AppComboBox<String> who = new AppComboBox<>(controller.practitionerLabels());
        who.setSelectedIndex(practitioner);
        AppTextField date = new AppTextField("yyyy-mm-dd");
        date.setText(java.time.LocalDate.now().plusDays(1).toString());
        AppTextField start = new AppTextField("HH:mm");
        start.setText("09:00");
        AppTextField end = new AppTextField("HH:mm");
        end.setText("12:00");
        AppComboBox<String> length = new AppComboBox<>("30", "45", "60");
        AppTextField fee = new AppTextField("0.00");
        fee.setText("85.00");
        setBody(Ui.stack(12,
                Ui.labelled("Practitioner", who),
                Ui.grid(2, 12, Ui.labelled("Date", date), Ui.labelled("Slot length (minutes)", length)),
                Ui.grid(2, 12, Ui.labelled("From", start), Ui.labelled("To", end)),
                Ui.labelled("Fee per slot ($)", fee)));
        addCancel();
        AppButton create = new AppButton("Create Slots", AppButton.Kind.PRIMARY);
        create.addActionListener(e -> {
            if (AppDialog.attempt(this, () -> {
                int n = controller.createSlots(who.getSelectedIndex(), date.getText(), start.getText(),
                        end.getText(), (String) length.getSelectedItem(), fee.getText());
                AppDialog.info(this, "Slots created", n + " draft slots created.");
            })) {
                dispose();
            }
        });
        getFooterPanel().add(create);
    }
}
