package com.mycompany.lab_10.view.reception;

import com.mycompany.lab_10.controller.OpenSlotsController;
import com.mycompany.lab_10.controller.TableData;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Banner;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.TableButtonColumn;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Live pool of open agency slots a receptionist can book for a patient. The list refreshes every few
 * seconds so slots booked by other clinics disappear.
 *
 * @author syedahmed
 * @version 1.0
 */
public class OpenSlotsPanel extends JPanel implements Refreshable {

    private final OpenSlotsController controller;
    private final Banner conflict = new Banner("Slot just booked by another clinic", " ", true);
    private final AppComboBox<String> specialty;
    private final AppComboBox<String> practitioner;
    private final AppTextField date = new AppTextField("yyyy-mm-dd (optional)");
    private final JLabel count = Ui.muted(" ");
    private final DataTable table = new DataTable(new String[] {"Slot ID", "When", "Practitioner", "Specialty",
        "Fee", "Status", "Action"}, new Object[0][]).mono(0).muted(0).mono(1).bold(2).muted(3).mono(4).chips(5)
            .width(0, 90).width(1, 170).width(4, 80).width(5, 100).width(6, 120);
    private TableData data = new TableData(new Object[0][], new long[0]);

    /**
     * @param services application services
     * @param user     signed-in Receptionist
     */
    public OpenSlotsPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new OpenSlotsController(services, user);
        specialty = new AppComboBox<>(controller.specialties());
        practitioner = new AppComboBox<>(controller.practitioners());
        setOpaque(false);
        conflict.setVisible(false);

        specialty.setPreferredSize(new Dimension(200, 38));
        practitioner.setPreferredSize(new Dimension(200, 38));
        date.setPreferredSize(new Dimension(170, 38));
        specialty.addActionListener(e -> refresh());
        practitioner.addActionListener(e -> refresh());
        date.addActionListener(e -> refresh());

        AppButton simulate = new AppButton("Simulate Conflict", AppButton.Kind.SECONDARY).small();
        simulate.addActionListener(e -> AppDialog.attempt(SwingUtilities.getWindowAncestor(this), () -> {
            String message = controller.simulateConflict();
            refresh();
            conflict.showMessage("Slot just booked by another clinic", message);
        }));
        AppButton refresh = new AppButton("Refresh Live Slots", AppButton.Kind.PRIMARY);
        refresh.addActionListener(e -> refresh());

        JPanel filters = Ui.transparent(new BorderLayout());
        filters.setBorder(Ui.pad(14, 16, 14, 16));
        JPanel fields = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 14, 0));
        fields.add(Ui.labelled("Specialty", specialty));
        fields.add(Ui.labelled("Practitioner", practitioner));
        fields.add(Ui.labelled("Date", date));
        JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(simulate);
        buttons.add(refresh);
        JPanel btnWrap = Ui.transparent(new BorderLayout());
        btnWrap.add(buttons, BorderLayout.SOUTH);
        filters.add(fields, BorderLayout.WEST);
        filters.add(btnWrap, BorderLayout.EAST);

        table.width(5, 110).width(6, 130);
        TableButtonColumn.install(table, 6, AppButton.Kind.PRIMARY, r -> "Book Slot", this::book);
        Card card = new Card("Available Agency Slots", "Slots disappear immediately for all clinics once payment is "
                + "recorded.", count).body(table.scroll());
        add(Ui.stack(16, conflict, new Card().body(filters), card), BorderLayout.CENTER);

        Timer live = new Timer(5000, e -> {
            if (isShowing() && !table.isEditing()) {
                refresh();
            }
        });
        live.start();
    }

    private void book(int row) {
        var owner = SwingUtilities.getWindowAncestor(this);
        long slotId = data.idAt(row);
        BookingDialog d = new BookingDialog(owner, controller, slotId, data.rows()[row][0] + " • "
                + data.rows()[row][2], (String) data.rows()[row][4], conflict::showMessage);
        d.open();
        refresh();
    }

    @Override
    public void refresh() {
        try {
            data = controller.load((String) specialty.getSelectedItem(), (String) practitioner.getSelectedItem(),
                    date.getText());
            table.setRows(data.rows());
            count.setText("Showing " + data.rows().length + " open slots");
        } catch (com.mycompany.lab_10.service.BusinessRuleException ex) {
            AppDialog.info(SwingUtilities.getWindowAncestor(this), "Check the filters", ex.getMessage());
        }
    }
}
