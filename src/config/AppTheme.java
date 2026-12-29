package config;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/** Shared colors and fonts so every screen looks the same. */
public class AppTheme {

    public static final Color DARK = new Color(60, 40, 30);
    public static final Color LIGHT = new Color(250, 245, 238);
    public static final Color ACCENT = new Color(176, 110, 60);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 14);

    private AppTheme() { }

    public static void styleNavButton(JButton b) {
        b.setFont(NORMAL);
        b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(180, 40));
        b.setAlignmentX(0f);
    }
}
