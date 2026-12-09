package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.TableData;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.Window;

/**
 * Lists appointments affected by a leave together with the nearest open slots of the same specialty.
 *
 * @author syedahmed
 * @version 1.0
 */
public class LeaveImpactDialog extends AppDialog {

    /**
     * @param owner  parent window
     * @param impact rows {appointment, patient, clinic, original, suggestion}
     */
    public LeaveImpactDialog(Window owner, TableData impact) {
        super(owner, "Leave recorded", impact.rows().length == 0 ? "No booked appointments were affected."
                : impact.rows().length + " booked appointments were withdrawn. Each clinic has been notified "
                + "with the suggested alternative.", 780);
        DataTable t = new DataTable(new String[] {"Appointment", "Patient", "Clinic", "Original", "Suggested slot"},
                impact.rows()).mono(0).bold(1);
        t.setRowHeight(40);
        setBody(Ui.stack(0, t.scroll()));
        addAction("Done", AppButton.Kind.PRIMARY, null);
    }
}
