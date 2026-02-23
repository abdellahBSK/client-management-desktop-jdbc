package com.gestionclient.ui.theme;

import javax.swing.*;
import javax.swing.UIManager.*;
import java.awt.*;

/**
 * Centralised UI theme: colours, fonts, spacing, and Nimbus L&F initialisation.
 *
 * <p>All view classes consume constants from this class instead of hard-coding
 * colours or font sizes. Changing the look of the entire application requires
 * editing only this file.</p>
 */
public final class AppTheme {

    // ── Colour Palette ────────────────────────────────────────────────────────

    /** Dark navy — sidebar background */
    public static final Color COLOR_SIDEBAR_BG    = new Color(0x1A, 0x1F, 0x36);
    /** Slightly lighter navy — sidebar hover */
    public static final Color COLOR_SIDEBAR_HOVER = new Color(0x25, 0x2D, 0x52);
    /** Bright blue — primary accent (buttons, selections) */
    public static final Color COLOR_PRIMARY       = new Color(0x4F, 0x6E, 0xF2);
    /** Darker primary for button hover state */
    public static final Color COLOR_PRIMARY_DARK  = new Color(0x3A, 0x56, 0xD4);
    /** Red for delete actions */
    public static final Color COLOR_DANGER        = new Color(0xEF, 0x44, 0x44);
    /** Darker red for danger hover */
    public static final Color COLOR_DANGER_DARK   = new Color(0xDC, 0x26, 0x26);
    /** Green for success/add actions */
    public static final Color COLOR_SUCCESS       = new Color(0x22, 0xC5, 0x5E);
    /** Amber for edit actions */
    public static final Color COLOR_WARNING       = new Color(0xF5, 0x9E, 0x0B);
    /** Darker amber for hover */
    public static final Color COLOR_WARNING_DARK  = new Color(0xD9, 0x77, 0x06);

    /** Main content area background */
    public static final Color COLOR_CONTENT_BG    = new Color(0xF1, 0xF5, 0xF9);
    /** White cards / panels */
    public static final Color COLOR_CARD_BG       = Color.WHITE;
    /** Table header background */
    public static final Color COLOR_TABLE_HEADER  = new Color(0x1A, 0x1F, 0x36);
    /** Table alternate row */
    public static final Color COLOR_TABLE_ALT_ROW = new Color(0xF8, 0xFA, 0xFF);
    /** Table row selection */
    public static final Color COLOR_TABLE_SELECT  = new Color(0xDB, 0xE4, 0xFF);
    /** Table foreground (selected) */
    public static final Color COLOR_TABLE_SEL_FG  = new Color(0x1A, 0x1F, 0x36);

    /** Primary text */
    public static final Color COLOR_TEXT_PRIMARY   = new Color(0x1E, 0x29, 0x3B);
    /** Secondary / muted text */
    public static final Color COLOR_TEXT_SECONDARY = new Color(0x64, 0x74, 0x8B);
    /** Sidebar text (light) */
    public static final Color COLOR_SIDEBAR_TEXT   = new Color(0xCB, 0xD5, 0xE1);
    /** Sidebar active item text */
    public static final Color COLOR_SIDEBAR_ACTIVE = Color.WHITE;

    /** Status bar background */
    public static final Color COLOR_STATUS_BG      = new Color(0xE2, 0xE8, 0xF0);
    /** Status success colour */
    public static final Color COLOR_STATUS_SUCCESS  = new Color(0x16, 0xA3, 0x4A);
    /** Status error colour */
    public static final Color COLOR_STATUS_ERROR    = new Color(0xDC, 0x26, 0x26);
    /** Status info colour */
    public static final Color COLOR_STATUS_INFO     = new Color(0x26, 0x63, 0xEB);

    // ── Fonts ─────────────────────────────────────────────────────────────────

    /** Base sans-serif font family (falls back to system default) */
    private static final String FONT_FAMILY = "Segoe UI";

    public static final Font FONT_LARGE      = new Font(FONT_FAMILY, Font.BOLD,  20);
    public static final Font FONT_MEDIUM     = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_MEDIUM_B   = new Font(FONT_FAMILY, Font.BOLD,  14);
    public static final Font FONT_SMALL      = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BUTTON     = new Font(FONT_FAMILY, Font.BOLD,  13);
    public static final Font FONT_SIDEBAR    = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_SIDEBAR_H  = new Font(FONT_FAMILY, Font.BOLD,  16);
    public static final Font FONT_TABLE_HEAD = new Font(FONT_FAMILY, Font.BOLD,  13);
    public static final Font FONT_TABLE_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);

    // ── Spacing ───────────────────────────────────────────────────────────────

    public static final int PAD_S   =  8;
    public static final int PAD_M   = 16;
    public static final int PAD_L   = 24;
    public static final int PAD_XL  = 40;

    /** Standard sidebar width */
    public static final int SIDEBAR_WIDTH = 240;
    /** Standard table row height */
    public static final int TABLE_ROW_H   =  40;
    /** Standard button height */
    public static final int BUTTON_H      =  38;

    // ── Constructor ───────────────────────────────────────────────────────────

    private AppTheme() {
        throw new UnsupportedOperationException("Theme class — not instantiable");
    }

    // ── Look & Feel setup ─────────────────────────────────────────────────────

    /**
     * Applies the Nimbus L&F with custom overrides and sets global UI defaults.
     * Must be called <em>before</em> any Swing window is created, on the EDT.
     */
    public static void apply() {
        try {
            for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Nimbus not available — fallback to system default
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        // ── Global Nimbus variable overrides ──────────────────────────────────
        UIManager.put("nimbusBase",               new Color(0x4F, 0x6E, 0xF2));
        UIManager.put("nimbusFocus",              COLOR_PRIMARY);
        UIManager.put("nimbusSelectionBackground",COLOR_PRIMARY);
        UIManager.put("nimbusSelectedText",       Color.WHITE);
        UIManager.put("control",                  COLOR_CONTENT_BG);
        UIManager.put("text",                     COLOR_TEXT_PRIMARY);

        // Table styling
        UIManager.put("Table.background",         COLOR_CARD_BG);
        UIManager.put("Table.alternateRowColor",  COLOR_TABLE_ALT_ROW);
        UIManager.put("Table.selectionBackground",COLOR_TABLE_SELECT);
        UIManager.put("Table.selectionForeground",COLOR_TABLE_SEL_FG);
        UIManager.put("TableHeader.background",   COLOR_TABLE_HEADER);
        UIManager.put("TableHeader.foreground",   Color.WHITE);
        UIManager.put("TableHeader.font",         FONT_TABLE_HEAD);

        // Text field styling
        UIManager.put("TextField.background",     Color.WHITE);
        UIManager.put("TextField.foreground",     COLOR_TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",COLOR_PRIMARY);

        // ScrollPane
        UIManager.put("ScrollPane.border",        BorderFactory.createEmptyBorder());

        // Tooltip
        UIManager.put("ToolTip.background",       COLOR_TABLE_HEADER);
        UIManager.put("ToolTip.foreground",       Color.WHITE);
        UIManager.put("ToolTip.font",             FONT_SMALL);
    }
}
