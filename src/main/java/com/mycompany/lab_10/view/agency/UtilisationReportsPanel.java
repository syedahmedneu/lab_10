package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.ReportsController;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.CsvExport;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.StatCard;
import com.mycompany.lab_10.view.component.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Network-wide utilisation and revenue reports for the agency.
 *
 * @author syedahmed
 * @version 1.0
 */
public class UtilisationReportsPanel extends JPanel implements Refreshable {

    private final ReportsController controller;
    private final AppTextField from = new AppTextField("yyyy-mm-dd");
    private final AppTextField to = new AppTextField("yyyy-mm-dd");
    private final AppComboBox<String> clinic;
    private final StatCard published = new StatCard("Published Slots", "-", " ", Glyph.CALENDAR);
    private final StatCard utilisation = new StatCard("Utilisation", "-", "Booked / published", Glyph.TREND);
    private final StatCard noShow = new StatCard("No-Show Rate", "-", " ", Glyph.ALERT);
    private final StatCard revenue = new StatCard("Network Revenue", "-", "Card, insurance & cash", Glyph.CHART);
    private final DataTable byPractitioner = new DataTable(new String[] {"Practitioner", "Specialty", "Published",
        "Booked", "Completed", "No-Show", "Utilisation"}, new Object[0][]).right(2, 3, 4, 5, 6).accent(6).bold(0)
            .muted(1);
    private final DataTable byClinic = new DataTable(new String[] {"Clinic", "Bookings", "Completed",
        "Cancelled / No-Show", "Revenue"}, new Object[0][]).right(1, 2, 3, 4).bold(0).mono(4);
    private String csv = "";

    /**
     * @param services application services
     * @param user     signed-in Agency Admin
     */
    public UtilisationReportsPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new ReportsController(services, user);
        clinic = new AppComboBox<>(controller.clinicChoices());
        setOpaque(false);
        from.setText(controller.defaultFrom());
        to.setText(controller.defaultTo());
        from.setPreferredSize(new Dimension(140, 38));
        to.setPreferredSize(new Dimension(140, 38));
        clinic.setPreferredSize(new Dimension(220, 38));
        AppButton run = new AppButton("Run Report", AppButton.Kind.PRIMARY);
        run.addActionListener(e -> refresh());
        AppButton export = new AppButton("Export CSV", AppButton.Kind.SECONDARY).icon(Glyph.DOWNLOAD);
        export.addActionListener(e -> CsvExport.save(this, "utilisation-report.csv", csv));
        JPanel filters = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setBorder(Ui.pad(14, 16, 14, 16));
        filters.add(Ui.fieldLabel("From:"));
        filters.add(from);
        filters.add(Ui.fieldLabel("To:"));
        filters.add(to);
        filters.add(Ui.fieldLabel("Clinic:"));
        filters.add(clinic);
        filters.add(run);
        filters.add(export);

        add(Ui.stack(16, new Card().body(filters), Ui.grid(4, 16, published, utilisation, noShow, revenue),
                new Card("Utilisation by Practitioner", "Published slots vs. outcomes", null)
                        .body(byPractitioner.scroll()),
                new Card("Bookings and Revenue by Clinic", "Confirmed & paid appointments", null)
                        .body(byClinic.scroll())), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            var r = controller.run(from.getText(), to.getText(), (String) clinic.getSelectedItem());
            published.setValue(r.published());
            published.setNote(r.publishedNote());
            utilisation.setValue(r.utilisation());
            noShow.setValue(r.noShowRate());
            noShow.setNote(r.noShowNote());
            revenue.setValue(r.revenue());
            byPractitioner.setRows(r.practitioners().rows());
            byClinic.setRows(r.clinics().rows());
            csv = r.csv();
        } catch (com.mycompany.lab_10.service.BusinessRuleException ex) {
            AppDialog.info(SwingUtilities.getWindowAncestor(this), "Cannot run report", ex.getMessage());
        }
    }
}
