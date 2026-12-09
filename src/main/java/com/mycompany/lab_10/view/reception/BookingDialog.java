package com.mycompany.lab_10.view.reception;

import com.mycompany.lab_10.controller.OpenSlotsController;
import com.mycompany.lab_10.service.SlotTakenException;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppDialog;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.function.BiConsumer;
import javax.swing.JPanel;

/**
 * Booking dialog: choose the patient and payment method; the appointment is created once payment is recorded.
 *
 * @author syedahmed
 * @version 1.0
 */
public class BookingDialog extends AppDialog {

    /**
     * @param owner      parent window
     * @param controller open slots controller
     * @param slotId     slot being booked
     * @param summary    slot code and practitioner text
     * @param fee        fee text such as "$85.00"
     * @param onTaken    called with a title and message when another clinic took the slot first
     */
    public BookingDialog(Window owner, OpenSlotsController controller, long slotId, String summary, String fee,
            BiConsumer<String, String> onTaken) {
        super(owner, "Book Slot", summary, 480);
        AppComboBox<String> patient = new AppComboBox<>(controller.patientLabels());
        AppComboBox<String> method = new AppComboBox<>("Card", "Insurance", "Cash");

        AppTextField card = new AppTextField("4242 4242 4242 4242");
        AppTextField expiry = new AppTextField("MM/YY");
        AppTextField insId = new AppTextField("INS-000000");
        AppTextField covered = new AppTextField("80");
        covered.setText("80");
        AppTextField cash = new AppTextField("0.00");
        cash.setText(fee.replace("$", "").replace(",", ""));

        JPanel details = new JPanel(new CardLayout());
        details.setOpaque(false);
        details.add(Ui.grid(2, 12, Ui.labelled("Card number", card), Ui.labelled("Expiry", expiry)), "Card");
        details.add(Ui.grid(2, 12, Ui.labelled("Insurance ID", insId), Ui.labelled("Covered share (%)", covered)),
                "Insurance");
        details.add(Ui.labelled("Cash received ($)", cash), "Cash");
        method.addActionListener(e -> ((CardLayout) details.getLayout()).show(details,
                (String) method.getSelectedItem()));

        JPanel total = Ui.transparent(new BorderLayout());
        total.add(Ui.label("Session fee", Theme.font(Font.BOLD, 14), Theme.TEXT), BorderLayout.WEST);
        total.add(Ui.label(fee, Theme.mono(Font.BOLD, 16), Theme.PRIMARY), BorderLayout.EAST);

        setBody(Ui.stack(14, Ui.labelled("Patient", patient), Ui.labelled("Payment method", method), details, total));
        addCancel();
        AppButton ok = new AppButton("Record Payment & Book", AppButton.Kind.PRIMARY);
        ok.addActionListener(e -> {
            String m = (String) method.getSelectedItem();
            String a = "Card".equals(m) ? card.getText() : "Insurance".equals(m) ? insId.getText() : cash.getText();
            String b = "Card".equals(m) ? expiry.getText() : covered.getText();
            try {
                String message = controller.book(slotId, patient.getSelectedIndex(), m, a, b);
                dispose();
                AppDialog.info(owner, "Appointment booked", message);
            } catch (SlotTakenException ex) {
                dispose();
                onTaken.accept("Slot just booked by another clinic", ex.getMessage());
            } catch (com.mycompany.lab_10.service.BusinessRuleException ex) {
                AppDialog.info(this, "Cannot complete this booking", ex.getMessage());
            }
        });
        getFooterPanel().add(ok);
    }
}
