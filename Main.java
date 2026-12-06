package com.healthcare;

import com.healthcare.ui.LoginFrame;
import com.healthcare.ui.Theme;
import javax.swing.SwingUtilities;

/** Start the application from here. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LoginFrame().setVisible(true);
        });
    }
}
