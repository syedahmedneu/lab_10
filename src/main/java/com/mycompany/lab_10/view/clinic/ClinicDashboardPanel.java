package com.mycompany.lab_10.view.clinic;

import com.mycompany.lab_10.controller.ClinicReportsController;
import com.mycompany.lab_10.controller.EquipmentController;
import com.mycompany.lab_10.controller.ReceptionistsController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppFrame;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.StatCard;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.BorderLayout;
import java.util.Arrays;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Clinic overview: today's figures, equipment fault reports and receptionist accounts.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ClinicDashboardPanel extends JPanel implements Refreshable {

    private final ClinicReportsController reports;
    private final EquipmentController equipment;
    private final ReceptionistsController staffController;
    private final StatCard today = new StatCard("Today's Bookings", "-", " ", Glyph.CALENDAR_CHECK);
    private final StatCard receptionists = new StatCard("Active Receptionists", "-", " ", Glyph.USERS);
    private final StatCard operational = new StatCard("Operational Equipment", "-", " ", Glyph.WRENCH);
    private final StatCard revenue = new StatCard("Weekly Revenue", "-", "Card, Insurance & Cash", Glyph.CHART);
    private final FaultTable faults;
    private final DataTable staff = new DataTable(new String[] {"Staff Member", "Email", "Status"},
            new Object[0][]).bold(0).muted(1).chips(2);

    /**
     * @param services application services
     * @param user     signed-in Clinic Admin
     */
    public ClinicDashboardPanel(Services services, User user) {
        super(new BorderLayout());
        reports = new ClinicReportsController(services, user);
        equipment = new EquipmentController(services, user);
        staffController = new ReceptionistsController(services, user);
        faults = new FaultTable(equipment, this::refresh);
        setOpaque(false);
        staff.width(2, 100);
        Card faultCard = new Card("Equipment Fault Reports", "Submitted by visiting CareLink practitioners", null)
                .body(faults.scroll());
        AppButton manage = new AppButton("Manage", AppButton.Kind.LINK).small();
        manage.addActionListener(e -> ((AppFrame) SwingUtilities.getWindowAncestor(this)).showPage("staff"));
        Card staffCard = new Card("Receptionist Accounts", null, manage).body(staff.scroll());
        add(Ui.stack(16, Ui.grid(4, 16, today, receptionists, operational, revenue),
                Ui.columns(16, new double[] {3, 2}, faultCard, staffCard)), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        var s = reports.summary();
        today.setValue(s.todayBookings());
        today.setNote("Bookings today");
        int[] r = staffController.counts();
        receptionists.setValue(String.valueOf(r[0]));
        receptionists.setNote(r[1] + " accounts in total");
        int[] e = equipment.counts();
        operational.setValue(e[0] + " / " + e[1]);
        operational.setNote((e[1] - e[0]) + " flagged for repair");
        revenue.setValue(s.revenue());
        faults.reload();
        staff.setRows(Arrays.stream(staffController.rows().rows()).limit(3)
                .map(row -> new Object[] {row[0], row[1], row[3]}).toArray(Object[][]::new));
    }
}
