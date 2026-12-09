package com.mycompany.lab_10.view.agency;

import com.mycompany.lab_10.controller.ScheduleController;
import com.mycompany.lab_10.controller.ScheduleController.Day;
import com.mycompany.lab_10.controller.ScheduleController.Tile;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.Services;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.Icons.Glyph;
import com.mycompany.lab_10.view.component.Refreshable;
import com.mycompany.lab_10.view.component.StatusKind;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Weekly schedule builder: pick a practitioner and week, create slots, record leave and publish.
 *
 * @author syedahmed
 * @version 1.0
 */
public class ScheduleBuilderPanel extends JPanel implements Refreshable {

    private final ScheduleController controller;
    private final AppComboBox<String> practitioner;
    private final AppTextField week = new AppTextField("yyyy-mm-dd");
    private final JPanel gridHolder = Ui.transparent(new BorderLayout());

    /**
     * @param services application services
     * @param user     signed-in Agency Admin
     */
    public ScheduleBuilderPanel(Services services, User user) {
        super(new BorderLayout());
        controller = new ScheduleController(services, user);
        practitioner = new AppComboBox<>(controller.practitionerLabels());
        setOpaque(false);
        week.setText(controller.defaultWeek());
        week.setPreferredSize(new Dimension(120, 38));
        practitioner.setPreferredSize(new Dimension(245, 38));
        practitioner.addActionListener(e -> reload());
        week.addActionListener(e -> reload());

        AppButton create = new AppButton("Create Slots", AppButton.Kind.SECONDARY).icon(Glyph.PLUS_CIRCLE);
        create.addActionListener(e -> {
            new CreateSlotsDialog(SwingUtilities.getWindowAncestor(this), controller, practitioner.getSelectedIndex(),
                    week.getText()).open();
            reload();
        });
        AppButton leave = new AppButton("Add Leave", AppButton.Kind.WARNING).icon(Glyph.CALENDAR);
        leave.addActionListener(e -> {
            new AddLeaveDialog(SwingUtilities.getWindowAncestor(this), controller, practitioner.getSelectedIndex(),
                    week.getText()).open();
            reload();
        });
        AppButton publish = new AppButton("Publish Live", AppButton.Kind.PRIMARY).icon(Glyph.UPLOAD);
        publish.addActionListener(e -> {
            var owner = SwingUtilities.getWindowAncestor(this);
            if (AppDialog.confirm(owner, "Publish schedule",
                    "Draft slots for this week will become visible to every partner clinic immediately.",
                    "Publish Live", false)) {
                AppDialog.attempt(owner, () -> {
                    int n = controller.publish(practitioner.getSelectedIndex(), week.getText());
                    AppDialog.info(owner, "Schedule published", n + " slots are now live for all partner clinics.");
                });
                reload();
            }
        });

        JPanel left = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.add(Ui.fieldLabel("Practitioner:"));
        left.add(practitioner);
        left.add(Ui.fieldLabel("Week:"));
        left.add(week);
        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(create);
        right.add(leave);
        right.add(publish);
        JPanel toolbar = Ui.transparent(new BorderLayout());
        toolbar.setBorder(Ui.pad(14, 16, 14, 16));
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        add(Ui.stack(16, new Card().body(toolbar), gridHolder), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        reload();
    }

    private void reload() {
        gridHolder.removeAll();
        try {
            gridHolder.add(weekGrid(controller.week(practitioner.getSelectedIndex(), week.getText())),
                    BorderLayout.CENTER);
        } catch (com.mycompany.lab_10.service.BusinessRuleException ex) {
            AppDialog.info(SwingUtilities.getWindowAncestor(this), "Invalid week", ex.getMessage());
        }
        gridHolder.revalidate();
        gridHolder.repaint();
    }

    private static StatusKind kind(String status) {
        return switch (status) {
            case "Booked" -> StatusKind.BOOKED;
            case "Draft" -> StatusKind.DRAFT;
            default -> StatusKind.OPEN;
        };
    }

    private Card weekGrid(List<Day> days) {
        JPanel grid = new JPanel(new GridLayout(1, 5));
        grid.setOpaque(false);
        for (int i = 0; i < days.size(); i++) {
            Day day = days.get(i);
            boolean leave = day.tiles().stream().anyMatch(Tile::leave);
            JPanel col = new JPanel(new BorderLayout());
            col.setOpaque(!leave);
            col.setBackground(leave ? Theme.WARNING_SOFT : Theme.SURFACE);
            col.setBorder(i == 0 ? null : BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.OUTLINE_VARIANT));
            JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            head.setBackground(Theme.SURFACE_ALT);
            head.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.OUTLINE_VARIANT), Ui.pad(12, 14, 12, 14)));
            head.add(Ui.label(day.heading(), Theme.font(Font.BOLD, 13), Theme.TEXT));
            col.add(head, BorderLayout.NORTH);
            JPanel body = new JPanel();
            body.setOpaque(false);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setBorder(Ui.pad(12, 12, 12, 12));
            boolean first = true;
            for (Tile t : day.tiles()) {
                if (!first) {
                    body.add(Box.createVerticalStrut(8));
                }
                first = false;
                body.add(t.leave() ? SlotTile.leave(t.time(), t.where()) : SlotTile.slot(t.time(), kind(t.status()),
                        t.where()));
            }
            body.add(Box.createVerticalGlue());
            col.add(body, BorderLayout.CENTER);
            grid.add(col);
        }
        Card card = new Card().body(grid);
        card.setPreferredSize(new Dimension(100, 420));
        return card;
    }
}
