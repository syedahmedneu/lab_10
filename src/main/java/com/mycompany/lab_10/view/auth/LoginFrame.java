package com.mycompany.lab_10.view.auth;

import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import com.mycompany.lab_10.service.BusinessRuleException;
import com.mycompany.lab_10.controller.AuthController;
import com.mycompany.lab_10.view.Navigator;
import com.mycompany.lab_10.view.component.AppButton;
import com.mycompany.lab_10.view.component.AppComboBox;
import com.mycompany.lab_10.view.component.AppPasswordField;
import com.mycompany.lab_10.view.component.AppTextField;
import com.mycompany.lab_10.view.component.Card;
import com.mycompany.lab_10.view.component.Icons;
import com.mycompany.lab_10.view.component.Ui;
import com.mycompany.lab_10.view.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Sign-in window shared by all four roles.
 *
 * @author syedahmed
 * @version 1.0
 */
public class LoginFrame extends JFrame {

    private final AuthController controller = new AuthController();
    private final AppComboBox<String> enterprise = new AppComboBox<>(controller.enterpriseNames());
    private final AppTextField email = new AppTextField("name@organisation.org");
    private final AppPasswordField password = new AppPasswordField();
    private final JLabel error = Ui.label(" ", Theme.font(Font.PLAIN, 12), Theme.ERROR);
    private final Map<Role, QuickFill> quick = new EnumMap<>(Role.class);

    /** Builds the sign-in window. */
    public LoginFrame() {
        super("CareLink — Sign in");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1000, 780);
        setMinimumSize(new Dimension(900, 760));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(Ui.pad(24, 48, 24, 48));
        root.add(topStrip(), BorderLayout.NORTH);
        JPanel centre = Ui.transparent(new GridBagLayout());
        centre.add(buildCard());
        root.add(centre, BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(null);
    }

    private JComponent topStrip() {
        JPanel strip = Ui.transparent(new BorderLayout());
        JPanel brand = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.add(new JLabel(new LogoIcon()));
        brand.add(Ui.label("CareLink", Theme.font(Font.BOLD, 17), Theme.TEXT));
        brand.add(Ui.label("Desktop v2.4", Theme.mono(Font.PLAIN, 11), Theme.TEXT_MUTED));
        strip.add(brand, BorderLayout.WEST);
        JPanel sync = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        sync.add(new JLabel(new DotIcon(Theme.SUCCESS)));
        sync.add(Ui.label("Live Slot Sync: Connected", Theme.font(Font.PLAIN, 12), Theme.SECONDARY));
        strip.add(sync, BorderLayout.EAST);
        return strip;
    }

    private JComponent footer() {
        JPanel f = Ui.transparent(new BorderLayout());
        f.add(Ui.muted("CareLink Agency Platform • Partner Clinics: Riverside Clinic, Northgate Physio"),
                BorderLayout.WEST);
        f.add(Ui.muted("Support Desk: ext. 4400"), BorderLayout.EAST);
        return f;
    }

    private JComponent buildCard() {
        Card card = new Card();
        card.setPreferredSize(new Dimension(420, 600));
        card.setBorder(Ui.pad(26, 26, 22, 26));

        JCheckBox keep = new JCheckBox("Keep this reception workstation signed in for 8 hours", true);
        keep.setOpaque(false);
        keep.setFont(Theme.font(Font.PLAIN, 12));
        keep.setForeground(Theme.SECONDARY);
        keep.setFocusPainted(false);

        AppButton signIn = new AppButton("Sign in to Workspace", AppButton.Kind.PRIMARY);
        signIn.setPreferredSize(new Dimension(100, 42));
        signIn.addActionListener(e -> submit());
        password.addActionListener(e -> submit());
        email.addActionListener(e -> submit());

        JLabel forgot = Ui.label("Forgot password?", Theme.font(Font.BOLD, 12), Theme.PRIMARY);
        forgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel passwordRow = Ui.transparent(new BorderLayout(0, 5));
        JPanel pwHead = Ui.transparent(new BorderLayout());
        pwHead.add(Ui.fieldLabel("Password"), BorderLayout.WEST);
        pwHead.add(forgot, BorderLayout.EAST);
        passwordRow.add(pwHead, BorderLayout.NORTH);
        passwordRow.add(password, BorderLayout.CENTER);

        JPanel quickGrid = Ui.grid(2, 8);
        for (Role r : Role.values()) {
            QuickFill q = new QuickFill(r.label(), controller.quickFill(r).enterprise());
            q.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    choose(r);
                }
            });
            quick.put(r, q);
            quickGrid.add(q);
        }
        JPanel quickBlock = Ui.transparent(new BorderLayout(0, 8));
        quickBlock.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.OUTLINE_VARIANT), Ui.pad(14, 0, 0, 0)));
        quickBlock.add(Ui.muted("Quick-fill role credentials:"), BorderLayout.NORTH);
        quickBlock.add(quickGrid, BorderLayout.CENTER);

        JPanel head = Ui.transparent(new BorderLayout(0, 4));
        head.add(Ui.label("Sign in to CareLink", Theme.font(Font.BOLD, 20), Theme.TEXT), BorderLayout.NORTH);
        head.add(Ui.muted("Practitioner scheduling and live multi-clinic booking platform."), BorderLayout.CENTER);

        JPanel form = Ui.stack(14,
                head,
                Ui.labelled("Enterprise / Clinic", enterprise),
                Ui.labelled("Work email", email),
                passwordRow,
                keep,
                error,
                signIn,
                quickBlock);
        card.body(form);
        return card;
    }

    private void choose(Role role) {
        AuthController.QuickFill fill = controller.quickFill(role);
        enterprise.setSelectedItem(fill.enterprise());
        email.setText(fill.email());
        password.setText(fill.password());
        error.setText(" ");
        quick.forEach((r, q) -> q.setSelected(r == role));
    }

    private void submit() {
        try {
            User user = controller.signIn(enterprise.getSelectedIndex(), email.getText(), password.getPassword());
            dispose();
            Navigator.openWorkspace(user, controller.enterpriseName(user));
        } catch (BusinessRuleException ex) {
            error.setText(ex.getMessage());
        }
    }

    /** Selectable role shortcut tile. */
    private static final class QuickFill extends JComponent {

        private final String title;
        private final String sub;
        private boolean selected;

        QuickFill(String title, String sub) {
            this.title = title;
            this.sub = sub;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(100, 44);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(selected ? Theme.SELECTION : Theme.SURFACE_ALT);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
            g2.setColor(selected ? Theme.PRIMARY : Theme.OUTLINE_VARIANT);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.BOLD, 12));
            g2.drawString(title, 10, 18);
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.font(Font.PLAIN, 12));
            g2.drawString(sub, 10, 34);
            g2.dispose();
        }
    }

    private static final class LogoIcon implements javax.swing.Icon {

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(x, y, 28, 28, 8, 8);
            Icons.of(Icons.Glyph.PLUS, 16, Color.WHITE).paintIcon(c, g2, x + 6, y + 6);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 28;
        }

        @Override
        public int getIconHeight() {
            return 28;
        }
    }

    private static final class DotIcon implements javax.swing.Icon {

        private final Color color;

        DotIcon(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, 7, 7);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 7;
        }

        @Override
        public int getIconHeight() {
            return 7;
        }
    }
}
