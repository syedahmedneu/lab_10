package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.RosterController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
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
 * List of partner clinics with an onboarding dialog.
 *
 * @author syedahmed
 * @version 1.0
 */
public class PartnerClinicsPanel extends JPanel implements Refreshable {

    private final RosterController controller;
    private final DataTable table = new DataTable(new String[] {"Clinic", "Address", "Admin Contact",
        "Bookings This Week", "Status"}, new Object[0][]).bold(0).muted(1).mono(2).right(3).chips(4);

    /**
     * @param services application services
     * @param user     signed-in Agency Admin
     */
    public PartnerClinicsPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new RosterController(services, user);
        setOpaque(false);
        table.width(2, 300);
        AppButton add = new AppButton("Onboard Clinic", AppButton.Kind.PRIMARY).icon(Glyph.PLUS_CIRCLE);
        add.addActionListener(e -> onboard());
        add(Ui.stack(0, new Card("Partner Clinics", "Clinics that book from the shared slot pool", add)
                .body(table.scroll())), BorderLayout.CENTER);
    }

    private void onboard() {
        AppDialog d = new AppDialog(SwingUtilities.getWindowAncestor(this), "Onboard Partner Clinic",
                "A Clinic Admin account is created for the contact below.", 460);
        AppTextField name = new AppTextField("e.g. Lakeside Health");
        AppTextField address = new AppTextField("Street, suburb");
        AppTextField admin = new AppTextField("Clinic Admin's full name");
        AppTextField email = new AppTextField("admin@clinic.org");
        AppTextField password = new AppTextField("At least 8 characters");
        d.setBody(Ui.stack(12, Ui.labelled("Clinic name", name), Ui.labelled("Address", address),
                Ui.labelled("Clinic Admin name", admin), Ui.labelled("Clinic Admin email", email),
                Ui.labelled("Temporary password", password)));
        d.addCancel();
        AppButton ok = new AppButton("Onboard", AppButton.Kind.PRIMARY);
        ok.addActionListener(e -> {
            if (AppDialog.attempt(d, () -> controller.onboardClinic(name.getText(), address.getText(),
                    admin.getText(), email.getText(), password.getText()))) {
                d.dispose();
                refresh();
            }
        });
        d.getFooterPanel().add(ok);
        d.open();
    }

    @Override
    public void refresh() {
        table.setRows(controller.clinics().rows());
    }
}
