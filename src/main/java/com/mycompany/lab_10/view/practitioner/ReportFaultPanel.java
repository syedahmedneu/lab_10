package com.mycompany.lab_10.view.practitioner;

import com.mycompany.lab_10.controller.FaultController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Form for reporting faulty clinic equipment plus the practitioner's earlier reports.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ReportFaultPanel extends JPanel implements Refreshable {

    private final FaultController controller;
    private final AppComboBox<String> clinic;
    private final AppComboBox<String> equipment = new AppComboBox<>();
    private final JTextArea desc = new JTextArea(5, 20);
    private final DataTable mine = new DataTable(new String[] {"Report", "Equipment", "Clinic", "Reported",
        "Status"}, new Object[0][]).mono(0).bold(1).muted(2).chips(4);

    /**
     * @param services application services
     * @param user     signed-in practitioner
     */
    public ReportFaultPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new FaultController(services, user);
        clinic = new AppComboBox<>(controller.clinicNames());
        setOpaque(false);
        clinic.addActionListener(e -> loadEquipment());

        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setFont(Theme.font(Font.PLAIN, 13));
        desc.setBorder(Ui.pad(8, 10, 8, 10));
        JScrollPane descScroll = new JScrollPane(desc);
        descScroll.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE));
        descScroll.setPreferredSize(new Dimension(100, 120));

        AppButton submit = new AppButton("Submit Fault Report", AppButton.Kind.PRIMARY);
        submit.addActionListener(e -> {
            var owner = SwingUtilities.getWindowAncestor(this);
            if (AppDialog.attempt(owner, () -> controller.submit(equipment.getSelectedIndex(), desc.getText()))) {
                desc.setText("");
                AppDialog.info(owner, "Fault reported",
                        "The Clinic Admin has been notified. The equipment is blocked until it is repaired.");
                refresh();
            }
        });
        JPanel submitRow = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        submitRow.add(submit);

        JPanel form = Ui.stack(14,
                Ui.grid(2, 14, Ui.labelled("Clinic", clinic), Ui.labelled("Equipment", equipment)),
                Ui.labelled("Describe the fault", descScroll), submitRow);
        form.setBorder(Ui.pad(4, 18, 18, 18));
        Card formCard = new Card("New Fault Report", "Goes straight to the clinic's Clinic Admin", null).body(form);
        Card history = new Card("My Recent Reports", null, null).body(mine.scroll());
        add(Ui.stack(16, formCard, history), BorderLayout.CENTER);
    }

    private void loadEquipment() {
        equipment.setModel(new DefaultComboBoxModel<>(controller.equipmentFor(clinic.getSelectedIndex())));
    }

    @Override
    public void refresh() {
        loadEquipment();
        mine.setRows(controller.myReports().rows());
    }
}
