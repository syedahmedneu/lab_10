package com.mycompany.lab_10.view.theme;

import com.mycompany.lab_10.view.component.SlimScrollBarUI;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.UIManager;

/**
 * Colour palette, typography and look-and-feel setup shared by every screen.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Theme {

    public static final Color PRIMARY = new Color(0x0F766E);
    public static final Color PRIMARY_HOVER = new Color(0x0D635C);
    public static final Color PRIMARY_DISABLED = new Color(0x8FB8B3);
    public static final Color PRIMARY_CONTAINER = new Color(0xCCFBF1);
    public static final Color PRIMARY_DARK = new Color(0x134E4A);
    public static final Color SECONDARY = new Color(0x475569);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BACKGROUND = new Color(0xF1F5F9);
    public static final Color SURFACE_ALT = new Color(0xF8FAFC);
    public static final Color OUTLINE = new Color(0xCBD5E1);
    public static final Color OUTLINE_VARIANT = new Color(0xE2E8F0);
    public static final Color ERROR = new Color(0xB91C1C);
    public static final Color ERROR_HOVER = new Color(0x991B1B);
    public static final Color ERROR_CONTAINER = new Color(0xFEE2E2);
    public static final Color WARNING = new Color(0xB45309);
    public static final Color WARNING_CONTAINER = new Color(0xFEF3C7);
    public static final Color WARNING_SOFT = new Color(0xFFFBEB);
    public static final Color WARNING_BORDER = new Color(0xD97706);
    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color SUCCESS_CONTAINER = new Color(0xDCFCE7);
    public static final Color BOOKED = new Color(0x1D4ED8);
    public static final Color BOOKED_CONTAINER = new Color(0xDBEAFE);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color TEXT_MUTED = new Color(0x64748B);
    public static final Color SELECTION = new Color(0xE6FAF6);

    private static final String SANS = pick("Inter", "Helvetica Neue", "Segoe UI", "SansSerif");
    private static final String MONO = pick("JetBrains Mono", "Menlo", "Consolas", "Monospaced");

    private Theme() {
    }

    private static String pick(String... names) {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String name : names) {
            if (available.contains(name)) {
                return name;
            }
        }
        return names[names.length - 1];
    }

    /**
     * Creates a proportional UI font.
     *
     * @param style {@link Font#PLAIN} or {@link Font#BOLD}
     * @param size point size
     * @return the font
     */
    public static Font font(int style, float size) {
        return new Font(SANS, style, 12).deriveFont(style, size);
    }

    /**
     * Creates a monospaced font used for ids, times and money.
     *
     * @param style {@link Font#PLAIN} or {@link Font#BOLD}
     * @param size point size
     * @return the font
     */
    public static Font mono(int style, float size) {
        return new Font(MONO, style, 12).deriveFont(style, size);
    }

    /** Installs the cross-platform look and feel and global defaults. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            // keep the platform default if Metal is unavailable
        }
        UIManager.put("Table.scrollPaneBorder", javax.swing.BorderFactory.createEmptyBorder());
        UIManager.put("ScrollPane.border", javax.swing.BorderFactory.createEmptyBorder());
        UIManager.put("ScrollBarUI", SlimScrollBarUI.class.getName());
        UIManager.put("Panel.background", SURFACE);
        UIManager.put("Label.font", font(Font.PLAIN, 13));
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
        UIManager.put("CheckBox.font", font(Font.PLAIN, 12));
        UIManager.put("CheckBox.background", SURFACE);
        UIManager.put("TextArea.font", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
    }
}
