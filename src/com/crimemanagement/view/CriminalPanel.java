package com.crimemanagement.view;

import com.crimemanagement.controller.CriminalController;
import com.crimemanagement.model.Criminal;
import com.crimemanagement.model.Date;
import com.crimemanagement.model.Gender;
import com.crimemanagement.ui.DatePicker;
import com.crimemanagement.util.DateUtil;
import com.crimemanagement.util.UiTheme;
import com.crimemanagement.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CriminalPanel extends JPanel {
    private final CriminalController controller;
    private final Runnable onChanged;
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField nicknameField = new JTextField();
    private final JTextField fatherField = new JTextField();
    private final JTextField ageField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JTextField occupationField = new JTextField();
    private final DatePicker birthDate = new DatePicker(true);
    private final JRadioButton maleButton = new JRadioButton("Male");
    private final JRadioButton femaleButton = new JRadioButton("Female");
    private final JRadioButton otherButton = new JRadioButton("Other");
    private final JRadioButton wantedYes = new JRadioButton("Yes");
    private final JRadioButton wantedNo = new JRadioButton("No");
    private final DatePicker arrestDate = new DatePicker();
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{
            "ID", "Name", "Nickname", "Age", "Birth Date", "Gender", "Address", "Occupation",
            "Most Wanted", "Arrest Date"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final RecordTablePanel tablePanel = new RecordTablePanel(tableModel);
    private String selectedId;
    private Criminal selectedCriminal;

    public CriminalPanel(CriminalController controller, Runnable onChanged) {
        super(new BorderLayout(0, 16));
        this.controller = controller;
        this.onChanged = onChanged;
        birthDate.setDate(null);
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));

        JPanel heading = heading("Criminal management", "Create and maintain individual criminal records.");
        add(heading, BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        tablePanel.getTable().getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) loadSelection();
        });
        tablePanel.setEmptyAction("Add First Record", this::prepareNewRecord);
        refresh();
    }

    public void refresh() {
        List<Criminal> records = controller.getAll();
        tableModel.setRowCount(0);
        for (Criminal criminal : records) {
            tableModel.addRow(new Object[]{criminal.getCriminalId(), criminal.getName(),
                    criminal.getNickname(), criminal.getAge(),
                    DateUtil.format(criminal.getBirthDate()), criminal.getGender(),
                    criminal.getAddress(), criminal.getOccupation(),
                    criminal.isMostWanted() ? "Yes" : "No", DateUtil.format(criminal.getArrestDate())});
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
        formCard.setLayout(new BorderLayout(0, 16));
        FormGrid fields = new FormGrid();
        fields.addField("Criminal ID", idField);
        fields.addField("Full name", nameField);
        fields.addField("Nickname", nicknameField);
        fields.addField("Father name", fatherField);
        fields.addField("Age", ageField);
        fields.addField("Address", addressField);
        fields.addField("Occupation", occupationField);
        fields.addField("Birth date", birthDate);
        fields.addField("Gender", radioGroup(maleButton, femaleButton, otherButton));
        fields.addField("Most wanted", radioGroup(wantedYes, wantedNo));
        fields.addField("Arrest date", arrestDate);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonBar.setOpaque(false);
        JButton save = UiTheme.button("Save Criminal", UiTheme.BLUE);
        JButton update = UiTheme.button("Update Criminal", UiTheme.NAVY);
        JButton delete = UiTheme.button("Delete Criminal", UiTheme.RED);
        JButton clear = UiTheme.button("Clear Form", Color.WHITE);
        save.addActionListener(event -> save());
        update.addActionListener(event -> update());
        delete.addActionListener(event -> delete());
        clear.addActionListener(event -> clear());
        buttonBar.add(save);
        buttonBar.add(update);
        buttonBar.add(delete);
        buttonBar.add(clear);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(buttonBar, BorderLayout.SOUTH);

        JPanel tableCard = UiTheme.surfacePanel();
        tableCard.setLayout(new BorderLayout());
        JLabel tableTitle = new JLabel("Criminal Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(UiTheme.NAVY);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(tablePanel, BorderLayout.CENTER);
        tablePanel.setOpaque(false);
        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);
        return content;
    }

    private void save() {
        try {
            controller.add(readForm());
            refresh();
            clear();
            changed("Criminal saved successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void update() {
        if (selectedId == null) {
            showError("Select a criminal from the table to update.");
            return;
        }
        try {
            controller.update(selectedId, readForm());
            refresh();
            clear();
            changed("Criminal updated successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void delete() {
        if (selectedId == null) {
            showError("Select a criminal from the table to delete.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete this criminal record?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            controller.delete(selectedId);
            refresh();
            clear();
            changed("Criminal deleted successfully.");
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private Criminal readForm() {
        String id = ValidationUtil.required(idField.getText(), "Criminal ID");
        String name = ValidationUtil.required(nameField.getText(), "Full name");
        int age = ValidationUtil.age(ageField.getText());
        Date dateOfBirth = birthDate.getDate();
        if (dateOfBirth == null && selectedCriminal == null) {
            throw new IllegalArgumentException("Birth date is required.");
        }
        Gender gender = maleButton.isSelected() ? Gender.MALE
                : femaleButton.isSelected() ? Gender.FEMALE : Gender.OTHER;
        Criminal criminal = new Criminal(id, name, nicknameField.getText().trim(),
                fatherField.getText().trim(), age, gender, addressField.getText().trim(),
                occupationField.getText().trim(),
                selectedCriminal == null ? "" : selectedCriminal.getBirthMark(),
                wantedYes.isSelected(), arrestDate.getDate());
        criminal.setBirthDate(dateOfBirth);
        return criminal;
    }

    private void loadSelection() {
        int viewRow = tablePanel.getTable().getSelectedRow();
        if (viewRow < 0) return;
        int row = tablePanel.getTable().convertRowIndexToModel(viewRow);
        Criminal record = controller.getAll().get(row);
        selectedCriminal = record;
        selectedId = record.getCriminalId();
        idField.setText(record.getCriminalId());
        idField.setEditable(false);
        nameField.setText(record.getName());
        nicknameField.setText(record.getNickname());
        fatherField.setText(record.getFatherName());
        ageField.setText(String.valueOf(record.getAge()));
        birthDate.setDate(record.getBirthDate());
        addressField.setText(record.getAddress());
        occupationField.setText(record.getOccupation());
        maleButton.setSelected(record.getGender() == Gender.MALE);
        femaleButton.setSelected(record.getGender() == Gender.FEMALE);
        otherButton.setSelected(record.getGender() == Gender.OTHER);
        wantedYes.setSelected(record.isMostWanted());
        wantedNo.setSelected(!record.isMostWanted());
        arrestDate.setDate(record.getArrestDate());
    }

    private void clear() {
        selectedId = null;
        selectedCriminal = null;
        idField.setEditable(true);
        idField.setText("");
        nameField.setText("");
        nicknameField.setText("");
        fatherField.setText("");
        ageField.setText("");
        birthDate.setDate(null);
        addressField.setText("");
        occupationField.setText("");
        maleButton.setSelected(true);
        wantedNo.setSelected(true);
        arrestDate.setDate(Date.today());
        tablePanel.clearSelection();
    }

    private void changed(String message) {
        onChanged.run();
        JOptionPane.showMessageDialog(this, message, "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(RuntimeException exception) {
        showError(exception.getMessage() == null ? "The record could not be saved." : exception.getMessage());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check the form", JOptionPane.WARNING_MESSAGE);
    }

    private static JPanel heading(String titleText, String subtitleText) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 5));
        panel.setOpaque(false);
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UiTheme.NAVY);
        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UiTheme.MUTED);
        panel.add(title);
        panel.add(subtitle);
        return panel;
    }

    private static JPanel radioGroup(JRadioButton... buttons) {
        JPanel group = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        group.setOpaque(false);
        ButtonGroup buttonGroup = new ButtonGroup();
        for (JRadioButton button : buttons) {
            buttonGroup.add(button);
            button.setOpaque(false);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            group.add(button);
        }
        buttons[0].setSelected(true);
        return group;
    }
}
