package com.crimemanagement.view;

import com.crimemanagement.controller.AssignmentController;
import com.crimemanagement.model.AssignmentStatus;
import com.crimemanagement.model.CaseAssignment;
import com.crimemanagement.model.CaseRecord;
import com.crimemanagement.model.Criminal;
import com.crimemanagement.model.Date;
import com.crimemanagement.ui.DatePicker;
import com.crimemanagement.util.DateUtil;
import com.crimemanagement.util.UiTheme;
import com.crimemanagement.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignmentPanel extends JPanel {
    private final AssignmentController controller;
    private final Runnable onChanged;
    private final JTextField idField = new JTextField();
    private final JComboBox<String> criminalBox = new JComboBox<String>();
    private final JComboBox<String> caseBox = new JComboBox<String>();
    private final JTextField officerField = new JTextField();
    private final JTextField roleField = new JTextField();
    private final DatePicker assignmentDate = new DatePicker();
    private final JComboBox<AssignmentStatus> statusBox =
            new JComboBox<AssignmentStatus>(AssignmentStatus.values());
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{
            "Assignment ID", "Criminal Name", "Case Title", "Officer",
            "Role", "Assignment Date", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final RecordTablePanel tablePanel = new RecordTablePanel(tableModel);
    private String selectedId;

    public AssignmentPanel(AssignmentController controller, Runnable onChanged) {
        super(new BorderLayout(0, 16));
        this.controller = controller;
        this.onChanged = onChanged;
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));

        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 5));
        heading.setOpaque(false);
        JLabel title = new JLabel("Case assignments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UiTheme.NAVY);
        JLabel subtitle = new JLabel("Connect a criminal to a case and track the investigation assignment.");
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
        String selectedCriminal = (String) criminalBox.getSelectedItem();
        String selectedCase = (String) caseBox.getSelectedItem();
        List<Criminal> criminals = controller.getCriminals();
        List<CaseRecord> cases = controller.getCases();
        criminalBox.removeAllItems();
        for (Criminal criminal : criminals) {
            criminalBox.addItem(criminal.getCriminalId());
        }
        caseBox.removeAllItems();
        for (CaseRecord record : cases) {
            caseBox.addItem(record.getCaseId());
        }
        restoreSelection(criminalBox, selectedCriminal);
        restoreSelection(caseBox, selectedCase);

        Map<String, String> criminalNames = new HashMap<String, String>();
        for (Criminal criminal : criminals) {
            criminalNames.put(criminal.getCriminalId(), criminal.getName());
        }
        Map<String, String> caseTitles = new HashMap<String, String>();
        for (CaseRecord record : cases) {
            caseTitles.put(record.getCaseId(), record.getTitle());
        }
        tableModel.setRowCount(0);
        for (CaseAssignment assignment : controller.getAll()) {
            tableModel.addRow(new Object[]{assignment.getAssignmentId(),
                    criminalNames.getOrDefault(assignment.getCriminalId(), assignment.getCriminalId()),
                    caseTitles.getOrDefault(assignment.getCaseId(), assignment.getCaseId()),
                    assignment.getOfficerName(), assignment.getRole(),
                    DateUtil.format(assignment.getAssignedDate()), assignment.getStatus()});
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
        fields.addField("Assignment ID", idField);
        fields.addField("Criminal", criminalBox);
        fields.addField("Case", caseBox);
        fields.addField("Officer name", officerField);
        fields.addField("Assignment role", roleField);
        fields.addField("Assignment date", assignmentDate);
        fields.addField("Assignment status", statusBox);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton save = UiTheme.button("Save Assignment", UiTheme.BLUE);
        JButton update = UiTheme.button("Update Assignment", UiTheme.NAVY);
        JButton delete = UiTheme.button("Delete Assignment", UiTheme.RED);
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
        JLabel tableTitle = new JLabel("Assignment Records");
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
            changed("Assignment saved successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void update() {
        if (selectedId == null) {
            showError("Select an assignment from the table to update.");
            return;
        }
        try {
            controller.update(selectedId, readForm());
            refresh();
            clear();
            changed("Assignment updated successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void delete() {
        if (selectedId == null) {
            showError("Select an assignment from the table to delete.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete this assignment?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            controller.delete(selectedId);
            refresh();
            clear();
            changed("Assignment deleted successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private CaseAssignment readForm() {
        String id = ValidationUtil.required(idField.getText(), "Assignment ID");
        String criminal = selectedIdValue(criminalBox, "criminal");
        String caseId = selectedIdValue(caseBox, "case");
        return new CaseAssignment(id, criminal, caseId, assignmentDate.getDate(),
                ValidationUtil.required(roleField.getText(), "Assignment role"),
                ValidationUtil.required(officerField.getText(), "Officer name"),
                (AssignmentStatus) statusBox.getSelectedItem());
    }

    private void loadSelection() {
        int viewRow = tablePanel.getTable().getSelectedRow();
        if (viewRow < 0) return;
        int row = tablePanel.getTable().convertRowIndexToModel(viewRow);
        CaseAssignment assignment = controller.getAll().get(row);
        selectedId = assignment.getAssignmentId();
        idField.setText(assignment.getAssignmentId());
        idField.setEditable(false);
        selectById(criminalBox, assignment.getCriminalId());
        selectById(caseBox, assignment.getCaseId());
        officerField.setText(assignment.getOfficerName());
        roleField.setText(assignment.getRole());
        assignmentDate.setDate(assignment.getAssignedDate());
        statusBox.setSelectedItem(assignment.getStatus());
    }

    private void clear() {
        selectedId = null;
        idField.setEditable(true);
        idField.setText("");
        if (criminalBox.getItemCount() > 0) criminalBox.setSelectedIndex(0);
        if (caseBox.getItemCount() > 0) caseBox.setSelectedIndex(0);
        officerField.setText("");
        roleField.setText("");
        assignmentDate.setDate(Date.today());
        statusBox.setSelectedItem(AssignmentStatus.ASSIGNED);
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

    private static String selectedIdValue(JComboBox<String> box, String label) {
        String value = (String) box.getSelectedItem();
        if (value == null) {
            throw new IllegalArgumentException("Create and select a " + label + " first.");
        }
        return value;
    }

    private static void selectById(JComboBox<String> box, String id) {
        for (int index = 0; index < box.getItemCount(); index++) {
            if (box.getItemAt(index).equals(id)) {
                box.setSelectedIndex(index);
                return;
            }
        }
    }

    private static void restoreSelection(JComboBox<String> box, String oldValue) {
        if (oldValue == null) return;
        for (int index = 0; index < box.getItemCount(); index++) {
            if (box.getItemAt(index).equals(oldValue)) {
                box.setSelectedIndex(index);
                return;
            }
        }
    }
}
