package com.finance.util;

import java.awt.*;

public class Theme {
    public static final Color BG_DARK = new Color(15, 23, 42);
    public static final Color BG_CARD = new Color(30, 41, 59);
    public static final Color BG_INPUT = new Color(51, 65, 85);
    public static final Color ACCENT_GREEN = new Color(34, 197, 94);
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);
    public static final Color ACCENT_PURPLE = new Color(168, 85, 247);
    public static final Color ACCENT_ORANGE = new Color(249, 115, 22);
    public static final Color ACCENT_RED = new Color(239, 68, 68);
    public static final Color ACCENT_YELLOW = new Color(234, 179, 8);
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    public static final Color BORDER = new Color(51, 65, 85);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_NUM = new Font("Segoe UI", Font.BOLD, 24);

    public static Font getFont(String name, int style, int size) {
        return new Font(name, style, size);
    }
}
