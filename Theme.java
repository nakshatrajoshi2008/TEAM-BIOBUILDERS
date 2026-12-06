package com.healthcare.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/** Colours and fonts, taken from the original CarePoint design. */
public final class Theme {
    public static final Color INK = new Color(0x172B45);
    public static final Color MUTED = new Color(0x66768C);
    public static final Color LINE = new Color(0xE3E8EF);
    public static final Color BLUE = new Color(0x326DE6);
    public static final Color BLUE_LIGHT = new Color(0xEDF3FF);
    public static final Color BACKGROUND = new Color(0xF6F8FB);
    public static final Color DANGER = new Color(0xB8404F);

    private Theme() { }

    public static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    /** Call once, before any window is created. */
    public static void install() {
        try {
            // The cross-platform look and feel makes the app look the same on every computer.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Using the default look and feel: " + e.getMessage());
        }
        FontUIResource plain = new FontUIResource(font(Font.PLAIN, 13));
        for (String key : new String[] {"Label", "TextField", "PasswordField", "TextArea", "ComboBox",
                "Table", "Button", "OptionPane.message", "OptionPane.button", "CheckBox"}) {
            UIManager.put(key.contains(".") ? key + "Font" : key + ".font", plain);
        }
        UIManager.put("TableHeader.font", font(Font.BOLD, 12));
        UIManager.put("TableHeader.cellBorder",
                javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("Label.foreground", INK);
    }
}
