package com.crimemanagement.view;

import com.crimemanagement.model.CaseRecord;
import com.crimemanagement.model.CaseStatus;
import com.crimemanagement.model.Criminal;
import com.crimemanagement.repository.AssignmentFileManager;
import com.crimemanagement.repository.CaseFileManager;
import com.crimemanagement.repository.CriminalFileManager;
import com.crimemanagement.util.DateUtil;
import com.crimemanagement.util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportsPanel extends JPanel {
    private final CriminalFileManager criminals;
    private final CaseFileManager cases;
    private final AssignmentFileManager assignments;
    private final JTabbedPane tabs = new JTabbedPane();
    private final DefaultTableModel criminalModel = new DefaultTableModel(new Object[]{
            "ID", "Name", "Gender", "Age", "Birth Date", "Most Wanted", "Arrest Date"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel caseModel = new DefaultTableModel(new Object[]{
            "Case Status / Crime Type", "Count"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public ReportsPanel(CriminalFileManager criminals, CaseFileManager cases,
                        AssignmentFileManager assignments) {
        super(new BorderLayout(0, 18));
        this.criminals = criminals;
        this.cases = cases;
        this.assignments = assignments;
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));

        JLabel title = new JLabel("Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(UiTheme.NAVY);
        add(title, BorderLayout.NORTH);

        JTable criminalTable = new JTable(criminalModel);
        JTable caseTable = new JTable(caseModel);
        UiTheme.styleTable(criminalTable);
        UiTheme.styleTable(caseTable);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("Criminal Report", new JScrollPane(criminalTable));
        tabs.addTab("Case Report", new JScrollPane(caseTable));
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    public void showCriminalReport() {
        tabs.setSelectedIndex(0);
        refresh();
    }

    public void showCaseReport() {
        tabs.setSelectedIndex(1);
        refresh();
    }

    public void refresh() {
        criminalModel.setRowCount(0);
        for (Criminal criminal : criminals.load()) {
            criminalModel.addRow(new Object[]{criminal.getCriminalId(), criminal.getName(),
                    criminal.getGender(), criminal.getAge(), DateUtil.format(criminal.getBirthDate()),
                    criminal.isMostWanted() ? "Yes" : "No",
                    DateUtil.format(criminal.getArrestDate())});
        }

        int open = 0;
        int investigating = 0;
        int closed = 0;
        Map<String, Integer> crimeCounts = new LinkedHashMap<String, Integer>();
        for (CaseRecord record : cases.load()) {
            if (record.getStatus() == CaseStatus.OPEN) open++;
            else if (record.getStatus() == CaseStatus.UNDER_INVESTIGATION) investigating++;
            else if (record.getStatus() == CaseStatus.CLOSED) closed++;
            String type = String.valueOf(record.getCrimeType());
            crimeCounts.put(type, crimeCounts.containsKey(type) ? crimeCounts.get(type) + 1 : 1);
        }
        caseModel.setRowCount(0);
        caseModel.addRow(new Object[]{"Open cases", open});
        caseModel.addRow(new Object[]{"Under investigation", investigating});
        caseModel.addRow(new Object[]{"Closed cases", closed});
        caseModel.addRow(new Object[]{"Total assignments", assignments.load().size()});
        for (Map.Entry<String, Integer> entry : crimeCounts.entrySet()) {
            caseModel.addRow(new Object[]{"Crime type: " + entry.getKey(), entry.getValue()});
        }
    }
}
