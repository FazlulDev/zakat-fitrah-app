package com.amilzakat.zakatfitrah.ui.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.util.HashSet;
import java.util.Set;

/**
 * Design token terpusat: warna, tipografi, radius, dan default Look and Feel.
 * Semua komponen UI mengambil nilai dari sini agar tampilan konsisten.
 */
public final class Theme {

    private Theme() {
    }

    // ---- Warna identitas -------------------------------------------------
    public static final Color EMERALD_DEEP = new Color(0x064E3B);
    public static final Color EMERALD_DARK = new Color(0x053D2E);
    public static final Color EMERALD = new Color(0x047857);
    public static final Color GREEN = new Color(0x10B981);
    public static final Color GREEN_SOFT = new Color(0xD1FAE5);
    public static final Color GOLD = new Color(0xD4A853);
    public static final Color GOLD_SOFT = new Color(0xF7EFDD);

    // ---- Latar -----------------------------------------------------------
    public static final Color BG = new Color(0xF8FAFC);
    public static final Color BG_ALT = new Color(0xF1F5F9);
    public static final Color CARD = Color.WHITE;
    public static final Color ROW_ALT = new Color(0xFBFDFC);

    // ---- Teks ------------------------------------------------------------
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color TEXT_SECONDARY = new Color(0x64748B);
    public static final Color TEXT_MUTED = new Color(0x94A3B8);

    // ---- Aksen -----------------------------------------------------------
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color WARNING = new Color(0xF59E0B);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color INFO = new Color(0x3B82F6);

    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color BORDER_STRONG = new Color(0xCBD5E1);

    // ---- Geometri --------------------------------------------------------
    public static final int RADIUS = 14;
    public static final int RADIUS_SM = 10;

    private static final String FAMILY = resolveFamily();

    // ---- Tipografi -------------------------------------------------------
    public static Font font(int style, float size) {
        return new Font(FAMILY, style, Math.round(size)).deriveFont(size);
    }

    public static final Font BODY = font(Font.PLAIN, 13f);
    public static final Font BODY_MEDIUM = font(Font.PLAIN, 13.5f);
    public static final Font SMALL = font(Font.PLAIN, 11.5f);
    public static final Font SEMIBOLD = font(Font.BOLD, 12.5f);
    public static final Font SECTION = font(Font.BOLD, 15f);
    public static final Font PAGE_TITLE = font(Font.BOLD, 22f);
    public static final Font CARD_VALUE = font(Font.BOLD, 21f);
    public static final Font WELCOME_TITLE = font(Font.BOLD, 25f);

    private static String resolveFamily() {
        Set<String> installed = new HashSet<>();
        for (String name : GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()) {
            installed.add(name);
        }
        for (String preferred : new String[]{
                "Plus Jakarta Sans", "Inter", "Manrope", "Segoe UI", "Arial"}) {
            if (installed.contains(preferred)) {
                return preferred;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    /** Dipanggil sekali sebelum UI dibuat. */
    public static void install() {
        FlatLightLaf.setup();

        UIManager.put("defaultFont", BODY);
        UIManager.put("Component.arc", RADIUS_SM);
        UIManager.put("Button.arc", RADIUS_SM);
        UIManager.put("TextComponent.arc", RADIUS_SM);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ProgressBar.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);
        UIManager.put("Component.focusColor", GREEN);
        UIManager.put("Component.borderColor", BORDER_STRONG);
        UIManager.put("Component.disabledBorderColor", BORDER);

        UIManager.put("Panel.background", BG);
        UIManager.put("Viewport.background", CARD);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);

        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", CARD);
        UIManager.put("ScrollBar.thumb", new Color(0xCBD5E1));

        UIManager.put("Table.rowHeight", 42);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.selectionBackground", GREEN_SOFT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.gridColor", BORDER);

        UIManager.put("TableHeader.background", CARD);
        UIManager.put("TableHeader.foreground", TEXT_SECONDARY);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);
        UIManager.put("TableHeader.height", 38);
        UIManager.put("TableHeader.font", font(Font.BOLD, 11f));

        UIManager.put("TextField.placeholderForeground", TEXT_MUTED);
        UIManager.put("ComboBox.buttonBackground", CARD);
        UIManager.put("CheckBox.font", BODY);
        UIManager.put("ToolTip.background", TEXT);
        UIManager.put("ToolTip.foreground", Color.WHITE);
    }
}
