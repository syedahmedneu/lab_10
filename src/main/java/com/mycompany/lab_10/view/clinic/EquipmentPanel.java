package com.mycompany.lab_10.view.clinic;

import com.mycompany.lab_10.controller.EquipmentController;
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
 * Equipment inventory and fault resolution for one clinic.
 *
 * @author syedahmed
 * @version 1.0
 */
public class EquipmentPanel extends JPanel implements Refreshable {

    private final EquipmentController controller;
    private final DataTable inventory = new DataTable(new String[] {"Asset Tag", "Equipment", "Location", "Status"},
            new Object[0][]).mono(0).bold(1).muted(2).chips(3);
    private final FaultTable faults;

    /**
     * @param services application services
     * @param user     signed-in Clinic Admin
     */
    public EquipmentPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new EquipmentController(services, user);
        faults = new FaultTable(controller, this::refresh);
        setOpaque(false);
        AppButton add = new AppButton("Add Equipment", AppButton.Kind.PRIMARY).icon(Glyph.PLUS_CIRCLE);
        add.addActionListener(e -> addEquipment());
        Card inv = new Card("Equipment Inventory", "Equipment with an open fault cannot be used until resolved", add)
                .body(inventory.scroll());
        Card faultCard = new Card("Fault Reports", "Submitted by visiting CareLink practitioners", null)
                .body(faults.scroll());
        add(Ui.stack(16, inv, faultCard), BorderLayout.CENTER);
    }

    private void addEquipment() {
        AppDialog d = new AppDialog(SwingUtilities.getWindowAncestor(this), "Add Equipment",
                "New equipment is available to practitioners straight away.", 440);
        AppTextField name = new AppTextField("e.g. Laser Therapy Unit");
        AppTextField tag = new AppTextField("EQ-120");
        AppTextField room = new AppTextField("Room 3");
        d.setBody(Ui.stack(12, Ui.labelled("Equipment name", name),
                Ui.grid(2, 12, Ui.labelled("Asset tag", tag), Ui.labelled("Room", room))));
        d.addCancel();
        AppButton ok = new AppButton("Add Equipment", AppButton.Kind.PRIMARY);
        ok.addActionListener(e -> {
            if (AppDialog.attempt(d, () -> controller.add(tag.getText(), name.getText(), room.getText()))) {
                d.dispose();
                refresh();
            }
        });
        d.getFooterPanel().add(ok);
        d.open();
    }

    @Override
    public void refresh() {
        inventory.setRows(controller.inventory().rows());
        faults.reload();
    }
}
