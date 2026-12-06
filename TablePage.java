package com.healthcare.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Base class for "title + search + table + buttons" screens.
 * A subclass only says how to load its items and how to show one item as a row.
 */
public abstract class TablePage<T> extends Page {
    private final DefaultTableModel model;
    private final JTable table;
    private final List<T> items = new ArrayList<>();
    private final JTextField search = new JTextField(18);
    private final JPanel buttons = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JLabel countLabel = Ui.muted(" ");

    protected TablePage(String title, String subtitle, String... columns) {
        model = Ui.tableModel(columns);
        table = Ui.table(model);

        JPanel heading = Ui.transparent(new GridLayout(2, 1, 0, 4));
        heading.add(Ui.title(title));
        heading.add(Ui.muted(subtitle));

        JPanel searchPanel = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        searchPanel.add(Ui.muted("Search"));
        Ui.styleField(search);
        search.setPreferredSize(new java.awt.Dimension(220, 34));
        searchPanel.add(search);

        JPanel top = Ui.transparent(new BorderLayout());
        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        JPanel card = Ui.card();
        card.add(buttons, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        card.add(countLabel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
        });
        addButton(Ui.button("Refresh"), this::refresh);
    }

    protected abstract List<T> load() throws SQLException;

    protected abstract Object[] toRow(T item);

    @Override
    public void refresh() {
        Ui.attempt(this, () -> {
            List<T> loaded = load();
            items.clear();
            model.setRowCount(0);
            for (T item : loaded) {
                items.add(item);
                model.addRow(toRow(item));
            }
            countLabel.setText(items.isEmpty() ? "No entries yet." : items.size() + (items.size() == 1 ? " entry" : " entries"));
        });
    }

    @SuppressWarnings("unchecked")
    private void filter() {
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) table.getRowSorter();
        String text = search.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
    }

    private void addButton(JButton button, Runnable onClick) {
        button.addActionListener(e -> onClick.run());
        JPanel spaced = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        spaced.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 8));
        spaced.add(button);
        buttons.add(spaced);
    }

    /** A button that does not need a selected row. */
    protected void toolbarButton(JButton button, Runnable onClick) {
        addButton(button, onClick);
    }

    /** A button that works on the selected row. */
    protected void rowButton(JButton button, Consumer<T> onClick) {
        addButton(button, () -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                Ui.info(this, "Select a row in the table first.");
            } else {
                onClick.accept(items.get(table.convertRowIndexToModel(row)));
            }
        });
    }

    /** Runs a change and reloads the table if it worked. */
    protected void perform(Ui.Action action) {
        if (Ui.attempt(this, action)) {
            refresh();
        }
    }
}
