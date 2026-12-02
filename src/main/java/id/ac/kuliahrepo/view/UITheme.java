package id.ac.kuliahrepo.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class UITheme {
    private UITheme() {}

    public static final Color BG_APP = new Color(248, 250, 252);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color PRIMARY = new Color(79, 70, 229);        // Indigo (Summary & Brand)
    public static final Color PRIMARY_LIGHT = new Color(238, 242, 255);
    public static final Color SOURCE_GREEN = new Color(5, 150, 105);   // Emerald (Source File)
    public static final Color SOURCE_LIGHT = new Color(236, 253, 245);
    public static final Color AMBER = new Color(217, 119, 6);          // Star / Leaderboard
    public static final Color AMBER_LIGHT = new Color(254, 243, 199);
    public static final Color DANGER = new Color(225, 29, 72);
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_BOLD_SMALL = new Font("SansSerif", Font.BOLD, 11);

    public static JButton createPrimaryButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setFont(FONT_BOLD_SMALL);
        badge.setBorder(new EmptyBorder(3, 8, 3, 8));
        return badge;
    }
}
