package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.ScheduleController;
import com.mycompany.lab_10.controller.TableData;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.Window;

/**
 * Dialog for recording practitioner leave; saving shows the appointments the leave affects.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AddLeaveDialog extends AppDialog {

    /**
     * @param owner        parent window
     * @param controller   schedule controller
     * @param practitioner selected practitioner index
     * @param weekText     week shown in the builder, used for the default dates
     */
    public AddLeaveDialog(Window owner, ScheduleController controller, int practitioner, String weekText) {
        super(owner, "Add Leave", "Slots in the leave period are withdrawn and booked clinics are notified.", 460);
        AppComboBox<String> who = new AppComboBox<>(controller.practitionerLabels());
        who.setSelectedIndex(practitioner);
        String day = java.time.LocalDate.now().plusDays(1).toString();
        AppTextField from = new AppTextField("yyyy-mm-dd");
        from.setText(day);
        AppTextField to = new AppTextField("yyyy-mm-dd");
        to.setText(day);
        AppComboBox<String> reason = new AppComboBox<>("Annual Leave", "Sick Leave", "Emergency Leave", "Training");
        setBody(Ui.stack(12, Ui.labelled("Practitioner", who),
                Ui.grid(2, 12, Ui.labelled("From", from), Ui.labelled("To", to)), Ui.labelled("Reason", reason)));
        addCancel();
        AppButton save = new AppButton("Save Leave", AppButton.Kind.WARNING);
        save.addActionListener(e -> {
            TableData[] result = new TableData[1];
            if (AppDialog.attempt(this, () -> result[0] = controller.addLeave(who.getSelectedIndex(),
                    from.getText(), to.getText(), (String) reason.getSelectedItem()))) {
                dispose();
                new LeaveImpactDialog(owner, result[0]).open();
            }
        });
        getFooterPanel().add(save);
    }
}
