package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.RosterController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Roster of agency practitioners with an onboarding dialog.
 *
 * @author syedahmed
 * @version 1.0
 */
public class PractitionersPanel extends JPanel implements Refreshable {

    private final RosterController controller;
    private final DataTable table = new DataTable(new String[] {"Practitioner", "Specialty", "Email",
        "Slots This Week", "Status"}, new Object[0][]).bold(0).muted(1).mono(2).right(3).chips(4);

    /**
     * @param services application services
     * @param user     signed-in Agency Admin
     */
    public PractitionersPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new RosterController(services, user);
        setOpaque(false);
        table.width(2, 280);
        AppButton add = new AppButton("Onboard Practitioner", AppButton.Kind.PRIMARY).icon(Glyph.PLUS_CIRCLE);
        add.addActionListener(e -> onboard());
        add(Ui.stack(0, new Card("Practitioners Roster", "Doctors and therapists supplied to partner clinics", add)
                .body(table.scroll())), BorderLayout.CENTER);
    }

    private void onboard() {
        AppDialog d = new AppDialog(SwingUtilities.getWindowAncestor(this), "Onboard Practitioner",
                "The practitioner receives a login and can see appointments across all clinics.", 460);
        AppTextField name = new AppTextField("e.g. Dr. Jamie Ford");
        AppComboBox<String> specialty = new AppComboBox<>(controller.specialties());
        AppTextField email = new AppTextField("name@carelink.org");
        AppTextField password = new AppTextField("At least 8 characters");
        d.setBody(Ui.stack(12, Ui.labelled("Full name", name), Ui.labelled("Specialty", specialty),
                Ui.labelled("Work email", email), Ui.labelled("Temporary password", password)));
        d.addCancel();
        AppButton ok = new AppButton("Onboard", AppButton.Kind.PRIMARY);
        ok.addActionListener(e -> {
            if (AppDialog.attempt(d, () -> controller.onboardPractitioner(name.getText(),
                    (String) specialty.getSelectedItem(), email.getText(), password.getText()))) {
                d.dispose();
                refresh();
            }
        });
        d.getFooterPanel().add(ok);
        d.open();
    }

    @Override
    public void refresh() {
        table.setRows(controller.practitioners().rows());
    }
}
