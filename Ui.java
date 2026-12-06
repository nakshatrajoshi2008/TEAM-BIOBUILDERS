package com.healthcare.ui;

import com.healthcare.util.ValidationException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Small factory methods, so that every screen looks the same. */
public final class Ui {
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Ui() { }

    /** Work that may fail because of bad input or a database problem. */
    @FunctionalInterface
    public interface Action {
        void run() throws SQLException;
    }

    /** Runs an action and shows any error in a dialog. Returns true on success. */
    public static boolean attempt(Component parent, Action action) {
        if (parent != null) {
            parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        try {
            action.run();
            return true;
        } catch (ValidationException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Please check",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent,
                    "A database error occurred.\nCheck that MySQL is running and db.properties is correct.\n\n"
                    + e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Unexpected error: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            if (parent != null) {
                parent.setCursor(Cursor.getDefaultCursor());
            }
        }
        return false;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "CarePoint", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static JLabel label(String text, int style, int size, Color colour) {
        JLabel label = new JLabel();
        // Never treat names typed by users as markup.
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setText(text);
        label.setFont(Theme.font(style, size));
        label.setForeground(colour);
        return label;
    }

    public static JLabel title(String text) {
        return label(text, Font.BOLD, 22, Theme.INK);
    }

    public static JLabel muted(String text) {
        return label(text, Font.PLAIN, 12, Theme.MUTED);
    }

    public static JButton primaryButton(String text) {
        return button(text, Theme.BLUE, Color.WHITE, Theme.BLUE);
    }

    public static JButton button(String text) {
        return button(text, Color.WHITE, Theme.BLUE, new Color(0xCBD9F6));
    }

    public static JButton dangerButton(String text) {
        return button(text, Color.WHITE, Theme.DANGER, new Color(0xF0C9CE));
    }

    private static JButton button(String text, Color background, Color foreground, Color border) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setOpaque(true);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setFocusPainted(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        return button;
    }

    /** A white box with a thin border. */
    public static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static JPanel transparent(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static void styleField(JComponent field) {
        field.setPreferredSize(new Dimension(260, 34));
        field.setBackground(Color.WHITE);
        if (field instanceof javax.swing.text.JTextComponent) {
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xCFD8E3)),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        }
    }

    /** A read-only table model. */
    public static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.LINE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.BLUE_LIGHT);
        table.setSelectionForeground(Theme.INK);
        table.setForeground(Theme.INK);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(Theme.BACKGROUND);
        table.getTableHeader().setForeground(Theme.MUTED);
        table.setDefaultRenderer(Object.class, new CellRenderer());
        return table;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        pane.getViewport().setBackground(Color.WHITE);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    /** Adds padding, a tooltip and status colours to table cells. */
    private static class CellRenderer extends DefaultTableCellRenderer {
        CellRenderer() {
            putClientProperty("html.disable", Boolean.TRUE);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            String text = String.valueOf(value);
            setForeground(statusColour(text));
            setFont(Theme.font(statusColour(text).equals(Theme.INK) ? Font.PLAIN : Font.BOLD, 12));
            setBackground(selected ? Theme.BLUE_LIGHT : Color.WHITE);
            return this;
        }
    }

    public static Color statusColour(String status) {
        switch (status) {
            case "Confirmed":
            case "Active":
            case "Open":
                return new Color(0x237A57);
            case "Pending":
                return new Color(0x9A6414);
            case "Cancelled":
            case "Inactive":
            case "Closed":
                return Theme.DANGER;
            case "Completed":
                return Theme.BLUE;
            default:
                return Theme.INK;
        }
    }
}
