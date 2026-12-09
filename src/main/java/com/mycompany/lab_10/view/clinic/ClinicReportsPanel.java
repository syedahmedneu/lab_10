package com.mycompany.lab_10.view.clinic;

import com.mycompany.lab_10.controller.ClinicReportsController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.CsvExport;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.MeterBar;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.StatCard;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.List;
import javax.swing.JPanel;

/**
 * Clinic bookings and revenue summary for the current week.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ClinicReportsPanel extends JPanel implements Refreshable {

    private final ClinicReportsController controller;
    private final StatCard bookings = new StatCard("Bookings This Week", "-", "Confirmed & paid", Glyph.CALENDAR_CHECK);
    private final StatCard completed = new StatCard("Completed", "-", " ", Glyph.TREND);
    private final StatCard lost = new StatCard("Cancelled / No-Show", "-", " ", Glyph.ALERT);
    private final StatCard revenue = new StatCard("Weekly Revenue", "-", "Card, Insurance & Cash", Glyph.CHART);
    private final DataTable table = new DataTable(new String[] {"Practitioner", "Specialty", "Bookings", "Completed",
        "Cancelled / No-Show", "Revenue"}, new Object[0][]).bold(0).muted(1).right(2, 3, 4, 5).mono(5);
    private final JPanel bars = Ui.transparent(new BorderLayout());
    private final Card byPractitioner;

    /**
     * @param services application services
     * @param user     signed-in Clinic Admin
     */
    public ClinicReportsPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new ClinicReportsController(services, user);
        setOpaque(false);
        AppButton export = new AppButton("Export CSV", AppButton.Kind.SECONDARY).icon(Glyph.DOWNLOAD);
        export.addActionListener(e -> CsvExport.save(this, "clinic-report.csv", controller.csv()));
        byPractitioner = new Card("Bookings by Practitioner", controller.weekLabel(), export).body(table.scroll());
        Card revenueCard = new Card("Revenue by Payment Method", "Recorded at booking", null).body(bars);
        add(Ui.stack(16, Ui.grid(4, 16, bookings, completed, lost, revenue),
                Ui.columns(16, new double[] {5, 3}, byPractitioner, revenueCard)), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        var s = controller.summary();
        bookings.setValue(s.bookings());
        completed.setValue(s.completed());
        completed.setNote(s.completedNote());
        lost.setValue(s.lost());
        lost.setNote(s.lostNote());
        revenue.setValue(s.revenue());
        table.setRows(controller.byPractitioner().rows());
        List<Object[]> split = controller.revenueByMethod();
        Color[] colors = {Theme.PRIMARY, Theme.BOOKED, Theme.SECONDARY};
        Component[] rows = new Component[split.size()];
        for (int i = 0; i < rows.length; i++) {
            Object[] r = split.get(i);
            double share = (Double) r[2];
            rows[i] = MeterBar.row((String) r[0], r[1] + " (" + Math.round(share * 100) + "%)", share, colors[i % 3]);
        }
        JPanel stack = Ui.stack(16, rows);
        stack.setBorder(Ui.pad(0, 18, 18, 18));
        bars.removeAll();
        bars.add(stack, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
