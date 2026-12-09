package com.mycompany.lab_10.view.reception;

import com.mycompany.lab_10.controller.PatientsController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppFrame;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.TableButtonColumn;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Patient directory for the receptionist's own clinic with a registration form.
 *
 * @author syedahmed
 * @version 1.0
 */
public class PatientsPanel extends JPanel implements Refreshable {

    private final PatientsController controller;
    private final DataTable table = new DataTable(new String[] {"Patient ID", "Full Name", "DOB", "Phone", "Action"},
            new Object[0][]).mono(0).muted(0).bold(1).muted(2).mono(3);
    private final JLabel count = Ui.muted(" ");
    private final AppTextField name = new AppTextField("e.g. Oliver Grant");
    private final AppTextField dob = new AppTextField("yyyy-mm-dd");
    private final AppTextField phone = new AppTextField("0415 220 890");
    private final AppTextField insurance = new AppTextField("INS-774019");

    /**
     * @param services   application services
     * @param user       signed-in Receptionist
     * @param clinicName the receptionist's clinic
     */
    public PatientsPanel(Services services, User user, String clinicName) {
        super(new BorderLayout());
        controller = new PatientsController(services, user);
        setOpaque(false);
        table.width(4, 120);
        TableButtonColumn.install(table, 4, AppButton.Kind.LINK, r -> "Book Slot",
                r -> ((AppFrame) SwingUtilities.getWindowAncestor(this)).showPage("slots"));
        Card list = new Card("Registered Patients — " + clinicName, null, count).body(table.scroll());

        AppButton register = new AppButton("Register Patient", AppButton.Kind.PRIMARY);
        register.setPreferredSize(new Dimension(100, 38));
        register.addActionListener(e -> {
            if (AppDialog.attempt(SwingUtilities.getWindowAncestor(this),
                    () -> controller.register(name.getText(), dob.getText(), phone.getText(), insurance.getText()))) {
                name.setText("");
                dob.setText("");
                phone.setText("");
                insurance.setText("");
                refresh();
            }
        });
        JPanel form = Ui.stack(12, Ui.labelled("Full name", name), Ui.labelled("Date of birth", dob),
                Ui.labelled("Phone number", phone), Ui.labelled("Medicare / Insurance ID", insurance), register);
        form.setBorder(Ui.pad(2, 18, 18, 18));
        Card formCard = new Card("Register New Patient", null, null).width(330).body(form);

        JPanel row = Ui.transparent(new BorderLayout(16, 0));
        row.add(list, BorderLayout.CENTER);
        row.add(formCard, BorderLayout.EAST);
        JPanel top = Ui.transparent(new BorderLayout());
        top.add(row, BorderLayout.NORTH);
        add(top, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        var data = controller.rows();
        table.setRows(data.rows());
        count.setText(data.rows().length + " patients");
    }
}
