package com.crimemanagement.view;

import com.crimemanagement.controller.CaseController;
import com.crimemanagement.model.CaseRecord;
import com.crimemanagement.model.CaseStatus;
import com.crimemanagement.model.CrimeType;
import com.crimemanagement.model.Date;
import com.crimemanagement.ui.DatePicker;
import com.crimemanagement.util.DateUtil;
import com.crimemanagement.util.UiTheme;
import com.crimemanagement.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CasePanel extends JPanel {
    private final CaseController controller;
    private final Runnable onChanged;
    private final JTextField idField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JComboBox<CrimeType> crimeTypeBox = new JComboBox<CrimeType>(CrimeType.values());
    private final JTextArea descriptionArea = new JTextArea(3, 25);
    private final JTextField locationField = new JTextField();
    private final JComboBox<CaseStatus> statusBox = new JComboBox<CaseStatus>(CaseStatus.values());
    private final DatePicker openingDate = new DatePicker();
    private final DatePicker closingDate = new DatePicker(true);
    private final JTextField officerField = new JTextField();
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{
            "Case ID", "Title", "Crime Type", "Location", "Status",
            "Opening Date", "Assigned Officer"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final RecordTablePanel tablePanel = new RecordTablePanel(tableModel);
    private String selectedId;

    public CasePanel(CaseController controller, Runnable onChanged) {
        super(new BorderLayout(0, 16));
        this.controller = controller;
        this.onChanged = onChanged;
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));

        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 5));
        heading.setOpaque(false);
        JLabel title = new JLabel("Case management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UiTheme.NAVY);
        JLabel subtitle = new JLabel("Track case details, status, dates, and the responsible officer.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UiTheme.MUTED);
        heading.add(title);
        heading.add(subtitle);
        add(heading, BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        tablePanel.getTable().getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) loadSelection();
        });
        tablePanel.setEmptyAction("Add First Record", this::prepareNewRecord);
        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (CaseRecord record : controller.getAll()) {
            tableModel.addRow(new Object[]{record.getCaseId(), record.getTitle(),
                    record.getCrimeType(), record.getLocation(), record.getStatus(),
                    DateUtil.format(record.getOpeningDate()), record.getAssignedOfficer()});
        }
    }

    public void prepareNewRecord() {
        clear();
        idField.requestFocusInWindow();
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        JPanel formCard = UiTheme.surfacePanel();
        formCard.setLayout(new BorderLayout(0, 14));
        FormGrid fields = new FormGrid();
        fields.addField("Case ID", idField);
        fields.addField("Case title", titleField);
        fields.addField("Crime type", crimeTypeBox);
        fields.addField("Case location", locationField);
        fields.addField("Case status", statusBox);
        fields.addField("Opening date", openingDate);
        fields.addField("Closing date", closingDate);
        fields.addField("Assigned officer", officerField);
        UiTheme.styleInput(descriptionArea);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        fields.addWideField("Case description", new JScrollPane(descriptionArea));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton save = UiTheme.button("Save Case", UiTheme.BLUE);
        JButton update = UiTheme.button("Update Case", UiTheme.NAVY);
        JButton delete = UiTheme.button("Delete Case", UiTheme.RED);
        JButton clear = UiTheme.button("Clear Form", Color.WHITE);
        save.addActionListener(event -> save());
        update.addActionListener(event -> update());
        delete.addActionListener(event -> delete());
        clear.addActionListener(event -> clear());
        actions.add(save);
        actions.add(update);
        actions.add(delete);
        actions.add(clear);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(actions, BorderLayout.SOUTH);

        JPanel tableCard = UiTheme.surfacePanel();
        tableCard.setLayout(new BorderLayout());
        JLabel tableTitle = new JLabel("Case Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(UiTheme.NAVY);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tablePanel.setOpaque(false);
        tableCard.add(tablePanel, BorderLayout.CENTER);
        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);
        return content;
    }

    private void save() {
        try {
            controller.add(readForm());
            refresh();
            clear();
            changed("Case saved successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void update() {
        if (selectedId == null) {
            showError("Select a case from the table to update.");
            return;
        }
        try {
            controller.update(selectedId, readForm());
            refresh();
            clear();
            changed("Case updated successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void delete() {
        if (selectedId == null) {
            showError("Select a case from the table to delete.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this case record?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            controller.delete(selectedId);
            refresh();
            clear();
            changed("Case deleted successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private CaseRecord readForm() {
        String id = ValidationUtil.required(idField.getText(), "Case ID");
        String title = ValidationUtil.required(titleField.getText(), "Case title");
        Date opened = openingDate.getDate();
        Date closed = closingDate.getDate();
        if (closed != null && DateUtil.toLocalDate(closed).isBefore(DateUtil.toLocalDate(opened))) {
            throw new IllegalArgumentException("Closing date cannot be before the opening date.");
        }
        return new CaseRecord(id, title, (CrimeType) crimeTypeBox.getSelectedItem(),
                descriptionArea.getText().trim(), locationField.getText().trim(),
                (CaseStatus) statusBox.getSelectedItem(), opened, closed,
                ValidationUtil.required(officerField.getText(), "Assigned officer"));
    }

    private void loadSelection() {
        int viewRow = tablePanel.getTable().getSelectedRow();
        if (viewRow < 0) return;
        int row = tablePanel.getTable().convertRowIndexToModel(viewRow);
        CaseRecord record = controller.getAll().get(row);
        selectedId = record.getCaseId();
        idField.setText(record.getCaseId());
        idField.setEditable(false);
        titleField.setText(record.getTitle());
        crimeTypeBox.setSelectedItem(record.getCrimeType());
        descriptionArea.setText(record.getDescription());
        locationField.setText(record.getLocation());
        statusBox.setSelectedItem(record.getStatus());
        openingDate.setDate(record.getOpeningDate());
        closingDate.setDate(record.getClosingDate());
        officerField.setText(record.getAssignedOfficer());
    }

    private void clear() {
        selectedId = null;
        idField.setEditable(true);
        idField.setText("");
        titleField.setText("");
        crimeTypeBox.setSelectedItem(CrimeType.OTHER);
        descriptionArea.setText("");
        locationField.setText("");
        statusBox.setSelectedItem(CaseStatus.OPEN);
        openingDate.setDate(Date.today());
        closingDate.setDate(null);
        officerField.setText("");
        tablePanel.clearSelection();
    }

    private void changed(String message) {
        onChanged.run();
        JOptionPane.showMessageDialog(this, message, "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(RuntimeException exception) {
        showError(exception.getMessage() == null
                ? "The record could not be saved." : exception.getMessage());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Please check the form", JOptionPane.WARNING_MESSAGE);
    }
}
