package com.mycompany.lab_10.view.clinic;

import com.mycompany.lab_10.controller.ReceptionistsController;
import com.mycompany.lab_10.controller.TableData;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.TableButtonColumn;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Receptionist account management for a clinic admin.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ReceptionistsPanel extends JPanel implements Refreshable {

    private final ReceptionistsController controller;
    private final DataTable table = new DataTable(new String[] {"Name", "Email", "Role", "Status", "Action"},
            new Object[0][]).bold(0).muted(1).muted(2).chips(3);
    private TableData data = new TableData(new Object[0][], new long[0]);

    /**
     * @param services application services
     * @param user     signed-in Clinic Admin
     */
    public ReceptionistsPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new ReceptionistsController(services, user);
        setOpaque(false);
        table.width(3, 130).width(4, 140);
        TableButtonColumn.install(table, 4, AppButton.Kind.SECONDARY, r -> (String) table.getValueAt(r, 4), r -> {
            if (AppDialog.attempt(SwingUtilities.getWindowAncestor(this), () -> controller.toggle(data.idAt(r)))) {
                refresh();
            }
        });
        AppButton add = new AppButton("Add Receptionist", AppButton.Kind.PRIMARY).icon(Glyph.PLUS_CIRCLE);
        add.addActionListener(e -> addReceptionist());
        add(Ui.stack(0, new Card("Receptionist Accounts", "Staff who can book slots for this clinic", add)
                .body(table.scroll())), BorderLayout.CENTER);
    }

    private void addReceptionist() {
        AppDialog d = new AppDialog(SwingUtilities.getWindowAncestor(this), "Add Receptionist",
                "They sign in with this email and the temporary password.", 440);
        AppTextField name = new AppTextField("e.g. Alex Morgan");
        AppTextField email = new AppTextField("name@clinic.org");
        AppTextField password = new AppTextField("At least 8 characters");
        d.setBody(Ui.stack(12, Ui.labelled("Full name", name), Ui.labelled("Work email", email),
                Ui.labelled("Temporary password", password)));
        d.addCancel();
        AppButton ok = new AppButton("Create Account", AppButton.Kind.PRIMARY);
        ok.addActionListener(e -> {
            if (AppDialog.attempt(d, () -> controller.add(name.getText(), email.getText(), password.getText()))) {
                d.dispose();
                refresh();
            }
        });
        d.getFooterPanel().add(ok);
        d.open();
    }

    @Override
    public void refresh() {
        data = controller.rows();
        table.setRows(data.rows());
    }
}
