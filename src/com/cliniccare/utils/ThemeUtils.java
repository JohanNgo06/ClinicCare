package com.cliniccare.utils;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;

public class ThemeUtils {
    public static final Color PRIMARY_TEAL  = Color.decode("#0F766E");
    public static final Color SIDEBAR_DARK  = Color.decode("#0F172A");
    public static final Color SIDEBAR_HOVER = Color.decode("#1E293B");
    public static final Color BG_LIGHT      = Color.decode("#F8FAFC");
    public static final Color BORDER_GRAY   = Color.decode("#E2E8F0");
    public static final Color DANGER_RED    = Color.decode("#DC2626");

    public static void initTheme() {
        FlatLightLaf.setup();
        Color teal = Color.decode("#0F766E");
        Color tealHover = Color.decode("#115E59");
        Color tealPressed = Color.decode("#134E4A");

        UIManager.put("Button.default.background", teal);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.default.focusedBackground", teal);
        UIManager.put("Button.default.hoverBackground", tealHover);
        UIManager.put("Button.default.pressedBackground", tealPressed);
        UIManager.put("Button.default.borderColor", teal);
        UIManager.put("Button.default.hoverBorderColor", tealHover);
        UIManager.put("Button.default.focusedBorderColor", tealHover);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Component.accentColor", PRIMARY_TEAL);
        UIManager.put("Component.focusColor", PRIMARY_TEAL);
        UIManager.put("Button.default.background", PRIMARY_TEAL);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.arc", 6);
        UIManager.put("Component.arc", 6);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("Component.borderColor", BORDER_GRAY);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", Color.decode("#F1F5F9"));
        UIManager.put("TableHeader.background", BG_LIGHT);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 12));
    }

    public static void styleCard(JPanel panel) {
        panel.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; background: #FFFFFF; border: 1,1,1,1,#E2E8F0");
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #0F766E; foreground: #FFFFFF; borderWidth: 0; font: bold");
    }

    public static void styleOutlineButton(JButton btn) {
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #FFFFFF; foreground: #0F172A; borderColor: #CBD5E1");
    }

    public static void styleDangerButton(JButton btn) {
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background: #DC2626; foreground: #FFFFFF; borderWidth: 0; font: bold");
    }

    public static void styleSearchField(JTextField txt, String placeholder) {
        txt.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        txt.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
    }

    public static void stylePasswordField(JPasswordField txt, String placeholder) {
        txt.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
    }

    public static void styleBadge(JLabel lbl, String bgHex, String fgHex) {
        lbl.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; background: " + bgHex + "; foreground: " + fgHex + "; border: 4,10,4,10");
    }
}