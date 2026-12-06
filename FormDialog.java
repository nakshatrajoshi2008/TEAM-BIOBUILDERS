package com.healthcare.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** A pop-up form. It stays open if saving fails, so nothing has to be typed again. */
public final class FormDialog {
    private FormDialog() { }

    /** Returns true if the user pressed the save button and the action succeeded. */
    public static boolean show(Component parent, String title, JComponent form, String saveText,
            Ui.Action onSave) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] saved = {false};

        JButton cancel = Ui.button("Close");
        cancel.addActionListener(e -> dialog.dispose());
        JButton save = Ui.primaryButton(saveText);
        save.addActionListener(e -> {
            if (Ui.attempt(dialog, onSave)) {
                saved[0] = true;
                dialog.dispose();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBackground(Color.WHITE);
        buttons.add(cancel);
        buttons.add(save);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        content.add(Ui.label(title, java.awt.Font.BOLD, 18, Theme.INK), BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return saved[0];
    }
}
