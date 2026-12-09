package com.mycompany.lab_10.view.reception;

import com.mycompany.lab_10.controller.AppointmentsController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * The clinic's appointments with reschedule and cancel actions (allowed up to 24 hours before).
 *
 * @author syedahmed
 * @version 1.0
 */
public class AppointmentsPanel extends JPanel implements Refreshable {

    private final AppointmentsController controller;
    private final DataTable table = new DataTable(new String[] {"Appointment", "Patient", "Practitioner", "When",
        "Fee", "Status"}, new Object[0][]).mono(0).muted(0).bold(1).muted(2).mono(3).mono(4).chips(5);
    private final AppButton reschedule = new AppButton("Reschedule", AppButton.Kind.SECONDARY);
    private final AppButton cancel = new AppButton("Cancel Appointment", AppButton.Kind.DESTRUCTIVE);

    /**
     * @param services application services
     * @param user     signed-in Receptionist
     */
    public AppointmentsPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new AppointmentsController(services, user);
        setOpaque(false);
        table.width(5, 130);
        reschedule.addActionListener(e -> reschedule());
        cancel.addActionListener(e -> cancel());
        table.getSelectionModel().addListSelectionListener(e -> syncButtons());
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.add(reschedule);
        actions.add(cancel);
        add(Ui.stack(0, new Card("Clinic Appointments", "Select a booked appointment to reschedule or cancel "
                + "(at least 24 hours ahead)", actions).body(table.scroll())), BorderLayout.CENTER);
        syncButtons();
    }

    private void syncButtons() {
        int row = table.getSelectedRow();
        boolean booked = row >= 0 && row < table.getRowCount() && controller.isBooked(row);
        reschedule.setEnabled(booked);
        cancel.setEnabled(booked);
    }

    private void cancel() {
        int row = table.getSelectedRow();
        var owner = SwingUtilities.getWindowAncestor(this);
        if (AppDialog.confirm(owner, "Cancel appointment", "The slot reopens for every partner clinic. "
                + "Appointments inside 24 hours cannot be cancelled.", "Cancel Appointment", true)
                && AppDialog.attempt(owner, () -> controller.cancel(row))) {
            refresh();
        }
    }

    private void reschedule() {
        int row = table.getSelectedRow();
        var owner = SwingUtilities.getWindowAncestor(this);
        new RescheduleDialog(owner, controller, row).open();
        refresh();
    }

    @Override
    public void refresh() {
        table.setRows(controller.load().rows());
        syncButtons();
    }
}
