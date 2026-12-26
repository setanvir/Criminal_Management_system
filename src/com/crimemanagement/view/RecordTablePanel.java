package com.crimemanagement.view;

import com.crimemanagement.util.UiTheme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.event.RowSorterEvent;
import javax.swing.event.RowSorterListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class RecordTablePanel extends JPanel {
    private final DefaultTableModel model;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField searchField = new JTextField(20);
    private final JLabel emptyMessage = new JLabel("", SwingConstants.CENTER);
    private final JButton emptyAction = UiTheme.button("Add First Record", UiTheme.BLUE);
    private final CardLayout centerLayout = new CardLayout();
    private final JPanel center = new JPanel(centerLayout);

    public RecordTablePanel(DefaultTableModel model) {
        super(new BorderLayout(0, 12));
        this.model = model;
        table = new JTable(model);
        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<DefaultTableModel>(model);
        table.setRowSorter(sorter);
        table.getAccessibleContext().setAccessibleName("Record table");

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        JLabel searchLabel = new JLabel("Search records");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchLabel.setForeground(UiTheme.MUTED);
        UiTheme.styleInput(searchField);
        searchField.setToolTipText("Filter the table by any visible column");
        searchField.getAccessibleContext().setAccessibleName("Search records");
        searchBar.add(searchLabel, BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        add(searchBar, BorderLayout.NORTH);

        emptyMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emptyMessage.setForeground(UiTheme.MUTED);
        center.add(new JScrollPane(table), "table");
        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setOpaque(false);
        JPanel emptyStack = new JPanel(new GridLayout(0, 1, 0, 12));
        emptyStack.setOpaque(false);
        emptyStack.add(emptyMessage);
        JPanel actionLine = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actionLine.setOpaque(false);
        actionLine.add(emptyAction);
        emptyStack.add(actionLine);
        emptyPanel.add(emptyStack);
        center.add(emptyPanel, "empty");
        add(center, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent event) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent event) { applyFilter(); }
        });
        model.addTableModelListener(new TableModelListener() {
            @Override public void tableChanged(TableModelEvent event) { updateEmptyState(); }
        });
        table.getRowSorter().addRowSorterListener(new RowSorterListener() {
            @Override public void sorterChanged(RowSorterEvent event) { updateEmptyState(); }
        });
        updateEmptyState();
    }

    public JTable getTable() {
        return table;
    }

    public void clearSelection() {
        table.clearSelection();
    }

    public void setEmptyAction(String title, Runnable action) {
        emptyAction.setText(title);
        for (java.awt.event.ActionListener listener : emptyAction.getActionListeners()) {
            emptyAction.removeActionListener(listener);
        }
        emptyAction.addActionListener(event -> action.run());
    }

    private void applyFilter() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(query)));
        }
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (model.getRowCount() == 0) {
            emptyMessage.setText("No records available.");
            emptyAction.setVisible(true);
            centerLayout.show(center, "empty");
        } else if (table.getRowCount() == 0) {
            emptyMessage.setText("No records match your search.");
            emptyAction.setVisible(false);
            centerLayout.show(center, "empty");
        } else {
            centerLayout.show(center, "table");
        }
    }
}
