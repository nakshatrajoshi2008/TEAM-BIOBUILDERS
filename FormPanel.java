package com.healthcare.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** A form with labels on the left and input fields on the right. */
public class FormPanel extends JPanel {
    private int row;

    public FormPanel() {
        super(new GridBagLayout());
        setBackground(Color.WHITE);
    }

    public <T extends JComponent> T addRow(String text, T field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(5, 0, 5, 14);
        add(Ui.label(text, Font.BOLD, 12, Theme.INK), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        add(field, c);
        return field;
    }

    public JTextField text(String label, String value) {
        JTextField field = new JTextField(value == null ? "" : value, 22);
        Ui.styleField(field);
        return addRow(label, field);
    }

    public JPasswordField password(String label) {
        JPasswordField field = new JPasswordField(22);
        Ui.styleField(field);
        return addRow(label, field);
    }

    @SafeVarargs
    public final <E> JComboBox<E> combo(String label, E... options) {
        JComboBox<E> box = new JComboBox<>();
        for (E option : options) {
            box.addItem(option);
        }
        Ui.styleField(box);
        return addRow(label, box);
    }

    public JTextArea area(String label, String value) {
        JTextArea area = new JTextArea(value == null ? "" : value, 3, 24);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane pane = Ui.scroll(area);
        pane.setMinimumSize(pane.getPreferredSize());
        addRow(label, pane);
        return area;
    }
}
