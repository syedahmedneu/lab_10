package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.AgencyDashboardController;
import com.mycompany.lab_10.controller.AgencyDashboardController.ClinicShare;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppFrame;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.Chip;
import com.mycompany.lab_10.view.component.CsvExport;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.MeterBar;
import com.mycompany.lab_10.view.component.NoticeCard;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.StatCard;
import com.mycompany.lab_10.view.component.StatusKind;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Agency overview: headline numbers, bookings per clinic, live alerts and practitioner utilisation.
 *
 * @author syedahmed
 * @version 1.0
 */
public class AgencyDashboardPanel extends JPanel implements Refreshable {

    private final AgencyDashboardController controller;
    private final StatCard practitioners = new StatCard("Active Practitioners", "-", " ", Glyph.PULSE);
    private final StatCard openSlots = new StatCard("Published Open Slots", "-", "Shared live across all clinics",
            Glyph.CALENDAR_CHECK);
    private final StatCard bookings = new StatCard("Bookings This Week", "-", "Confirmed and paid", Glyph.CLIPBOARD);
    private final StatCard utilisation = new StatCard("Agency Utilisation", "-", " ", Glyph.TREND);
    private final JPanel bars = Ui.transparent(new BorderLayout());
    private final JPanel alerts = Ui.transparent(new BorderLayout());
    private final DataTable table = new DataTable(new String[] {"Practitioner", "Specialty", "Published", "Booked",
        "Completed", "No-Show", "Utilisation"}, new Object[0][]).right(2, 3, 4, 5, 6).accent(6).bold(0).muted(1);
    private final Card perClinic;

    /**
     * @param services application services
     * @param user     signed-in Agency Admin
     */
    public AgencyDashboardPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new AgencyDashboardController(services, user);
        setOpaque(false);

        JPanel stats = Ui.grid(4, 16, practitioners, openSlots, bookings, utilisation);
        perClinic = new Card("Bookings per Clinic", "Confirmed & paid appointments", null).body(bars);

        AppButton openBuilder = new AppButton("Open Builder", AppButton.Kind.LINK).small();
        openBuilder.addActionListener(e -> ((AppFrame) SwingUtilities.getWindowAncestor(this)).showPage("schedule"));
        Card live = new Card("Live Schedule Alerts", null, openBuilder).body(alerts);

        AppButton export = new AppButton("Export CSV Report", AppButton.Kind.SECONDARY).icon(Glyph.DOWNLOAD);
        export.addActionListener(e -> CsvExport.save(this, "practitioner-utilisation.csv", controller.csv()));
        Card util = new Card("Practitioner Utilisation Report",
                "Published slots vs. booked, completed, and no-show outcomes", export).body(table.scroll());

        add(Ui.stack(16, stats, Ui.columns(16, new double[] {1, 1}, perClinic, live), util), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        var s = controller.stats();
        practitioners.setValue(s.practitioners());
        practitioners.setNote(s.practitionerNote());
        openSlots.setValue(s.openSlots());
        bookings.setValue(s.bookings());
        utilisation.setValue(s.utilisation());
        utilisation.setNote(s.utilisationNote());

        List<ClinicShare> shares = controller.clinicShares();
        Object[] rows = shares.stream().map(c -> (Object) MeterBar.row(c.name(),
                c.bookings() + " bookings (" + Math.round(c.share() * 1000) / 10.0 + "%)", c.share(),
                shares.indexOf(c) == shares.size() - 1 ? Theme.SECONDARY : Theme.PRIMARY)).toArray();
        JPanel stack = Ui.stack(16, java.util.Arrays.stream(rows).map(r -> (java.awt.Component) r)
                .toArray(java.awt.Component[]::new));
        stack.setBorder(Ui.pad(0, 18, 18, 18));
        bars.removeAll();
        bars.add(stack, BorderLayout.CENTER);

        String[][] a = controller.alerts();
        java.awt.Component[] cards = new java.awt.Component[a.length];
        for (int i = 0; i < a.length; i++) {
            boolean urgent = Boolean.parseBoolean(a[i][2]);
            cards[i] = new NoticeCard(a[i][0], a[i][1], new Chip(urgent ? StatusKind.ACTION_NEEDED
                    : StatusKind.PUBLISHED), urgent);
        }
        JPanel list = Ui.stack(12, cards);
        list.setBorder(Ui.pad(0, 18, 18, 18));
        alerts.removeAll();
        alerts.add(list, BorderLayout.CENTER);

        table.setRows(controller.utilisation().rows());
        revalidate();
        repaint();
    }
}
