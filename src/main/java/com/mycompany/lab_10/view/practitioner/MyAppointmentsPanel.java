package com.mycompany.lab_10.view.practitioner;

import com.mycompany.lab_10.controller.MyAppointmentsController;
import com.mycompany.lab_10.controller.TableData;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.Chip;
import com.mycompany.lab_10.view.component.DataTable;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.StatusKind;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Upcoming appointments across clinics with a detail pane for recording the outcome.
 *
 * @author syedahmed
 * @version 1.0
 */
public class MyAppointmentsPanel extends JPanel implements Refreshable {

    private final MyAppointmentsController controller;
    private final DataTable table = new DataTable(new String[] {"When", "Patient", "Clinic", "Status"},
            new Object[0][]).width(0, 190).width(3, 100);
    private final AppComboBox<String> filter;
    private final JTextArea notes = new JTextArea(5, 20);
    private final JLabel code = Ui.mono("");
    private final JPanel chipHolder = Ui.transparent(new BorderLayout());
    private final JLabel patient = Ui.label("", Theme.font(Font.BOLD, 17), Theme.TEXT);
    private final JLabel patientLine = Ui.muted("");
    private final JLabel clinicRoom = Ui.label("", Theme.font(Font.BOLD, 12), Theme.TEXT);
    private final JLabel time = Ui.label("", Theme.font(Font.BOLD, 12), Theme.TEXT);
    private final AppButton done = new AppButton("Mark Completed", AppButton.Kind.PRIMARY);
    private final AppButton noShow = new AppButton("Mark No-Show", AppButton.Kind.WARNING);
    private final AppButton fault = new AppButton("Report Equipment Fault", AppButton.Kind.SECONDARY)
            .icon(Glyph.WRENCH);
    private TableData data = new TableData(new Object[0][], new long[0]);

    /**
     * @param services     application services
     * @param user         signed-in practitioner
     * @param openFaultPage opens the fault report page
     */
    public MyAppointmentsPanel(Services services, User user, Runnable openFaultPage) {
        super(new BorderLayout());
        controller = new MyAppointmentsController(services, user);
        setOpaque(false);
        table.mono(0).bold(1).muted(2).chips(3);
        table.width(0, 190).width(3, 130);

        filter = new AppComboBox<>(controller.clinicChoices());
        filter.setPreferredSize(new Dimension(170, 36));
        filter.addActionListener(e -> refresh());
        Card list = new Card("Upcoming Schedule", "Select an appointment to record clinical notes or update status",
                filter).body(table.scroll());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail();
            }
        });

        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);
        notes.setFont(Theme.font(Font.PLAIN, 13));
        notes.setBorder(Ui.pad(8, 10, 8, 10));
        JScrollPane notesScroll = new JScrollPane(notes);
        notesScroll.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE));
        notesScroll.setPreferredSize(new Dimension(100, 110));

        done.addActionListener(e -> record(true));
        noShow.addActionListener(e -> record(false));
        fault.addActionListener(e -> openFaultPage.run());

        JPanel idRow = Ui.transparent(new BorderLayout());
        idRow.add(code, BorderLayout.WEST);
        idRow.add(chipHolder, BorderLayout.EAST);
        JPanel detail = Ui.transparent(new BorderLayout());
        detail.setBorder(Ui.pad(16, 18, 18, 18));
        detail.add(Ui.stack(14, Ui.stack(4, idRow, patient, patientLine),
                Ui.grid(2, 10, fact("Clinic", clinicRoom), fact("Time Slot", time)),
                Ui.labelled("Consultation Notes", notesScroll), Ui.grid(2, 10, done, noShow), fault),
                BorderLayout.CENTER);
        Card detailCard = new Card().width(380).body(detail);

        JPanel row = Ui.transparent(new BorderLayout(16, 0));
        row.add(list, BorderLayout.CENTER);
        row.add(detailCard, BorderLayout.EAST);
        add(Ui.stack(0, row), BorderLayout.CENTER);
    }

    private static JPanel fact(String label, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(0, 3)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                g.setColor(Theme.SURFACE_ALT);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g.setColor(Theme.OUTLINE_VARIANT);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }
        };
        p.setOpaque(false);
        p.setBorder(Ui.pad(10, 12, 10, 12));
        p.add(Ui.muted(label), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        int keep = table.getSelectedRow();
        data = controller.load((String) filter.getSelectedItem());
        table.setRows(data.rows());
        if (data.rows().length > 0) {
            int row = Math.max(0, Math.min(keep, data.rows().length - 1));
            table.setRowSelectionInterval(row, row);
        }
        showDetail();
    }

    private void showDetail() {
        int row = table.getSelectedRow();
        boolean has = row >= 0 && row < data.rows().length;
        done.setEnabled(false);
        noShow.setEnabled(false);
        notes.setEditable(false);
        chipHolder.removeAll();
        if (!has) {
            code.setText("");
            patient.setText("No appointment selected");
            patientLine.setText(" ");
            clinicRoom.setText("-");
            time.setText("-");
            notes.setText("");
        } else {
            var d = controller.detail(row);
            code.setText(d.code());
            patient.setText(d.patient());
            patientLine.setText(d.patientLine());
            clinicRoom.setText(d.clinicRoom());
            time.setText(d.time());
            notes.setText(d.notes());
            StatusKind kind = StatusKind.of(d.status());
            if (kind != null) {
                chipHolder.add(new Chip(kind), BorderLayout.CENTER);
            }
            done.setEnabled(d.open());
            noShow.setEnabled(d.open());
            notes.setEditable(d.open());
        }
        chipHolder.revalidate();
        chipHolder.repaint();
    }

    private void record(boolean completed) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        if (AppDialog.attempt(SwingUtilities.getWindowAncestor(this),
                () -> controller.record(row, completed, notes.getText()))) {
            refresh();
        }
    }
}
