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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {
    private final CriminalFileManager criminals;
    private final CaseFileManager cases;
    private final AssignmentFileManager assignments;
    private final Consumer<String> navigate;
    private final Consumer<String> openForm;
    private final JLabel criminalsValue = new JLabel("0");
    private final JLabel activeCasesValue = new JLabel("0");
    private final JLabel closedCasesValue = new JLabel("0");
    private final JLabel assignmentsValue = new JLabel("0");
    private final JLabel lastRefresh = new JLabel("Not refreshed");
    private final DefaultTableModel recentModel = new DefaultTableModel(new Object[]{
            "ID", "Name", "Gender", "Most Wanted", "Arrest Date"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable recentTable = new JTable(recentModel);
    private final CardLayout recentLayout = new CardLayout();
    private final JPanel recentContent = new JPanel(recentLayout);
    private final JLabel openCount = new JLabel("0");
    private final JLabel investigatingCount = new JLabel("0");
    private final JLabel closedCount = new JLabel("0");
    private final JProgressBar openBar = progressBar(UiTheme.BLUE);
    private final JProgressBar investigatingBar = progressBar(UiTheme.WARNING);
    private final JProgressBar closedBar = progressBar(UiTheme.GREEN);

    public DashboardPanel(CriminalFileManager criminals, CaseFileManager cases,
                          AssignmentFileManager assignments, Consumer<String> navigate,
                          Consumer<String> openForm) {
        super(new BorderLayout(0, 14));
        this.criminals = criminals;
        this.cases = cases;
        this.assignments = assignments;
        this.navigate = navigate;
        this.openForm = openForm;
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        add(createHeading(), BorderLayout.NORTH);
        add(createDashboardContent(), BorderLayout.CENTER);
        refreshCounts();
    }

    public void refreshCounts() {
        List<Criminal> allCriminals = criminals.load();
        List<CaseRecord> allCases = cases.load();
        List<com.crimemanagement.model.CaseAssignment> allAssignments = assignments.load();

        criminalsValue.setText(String.valueOf(allCriminals.size()));
        assignmentsValue.setText(String.valueOf(allAssignments.size()));

        int open = 0;
        int investigating = 0;
        int closed = 0;
        for (CaseRecord record : allCases) {
            if (record.getStatus() == CaseStatus.OPEN) open++;
            else if (record.getStatus() == CaseStatus.UNDER_INVESTIGATION) investigating++;
            else if (record.getStatus() == CaseStatus.CLOSED) closed++;
        }
        activeCasesValue.setText(String.valueOf(open + investigating));
        closedCasesValue.setText(String.valueOf(closed));
        updateStatusRow(open, investigating, closed);
        updateRecentRecords(allCriminals);
        lastRefresh.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM yyyy"))
                + "  " + java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private JPanel createHeading() {
        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);
        JPanel greeting = new JPanel(new GridLayout(0, 1, 0, 4));
        greeting.setOpaque(false);
        JLabel title = new JLabel("Welcome back, Administrator");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(UiTheme.NAVY);
        JLabel subtitle = new JLabel("Here is an overview of your criminal records and cases.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(UiTheme.MUTED);
        greeting.add(title);
        greeting.add(subtitle);
        JLabel date = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        date.setFont(new Font("Segoe UI", Font.BOLD, 13));
        date.setForeground(UiTheme.TEXT);
        date.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(9, 13, 9, 13)));
        heading.add(greeting, BorderLayout.CENTER);
        heading.add(date, BorderLayout.EAST);
        return heading;
    }

    private JComponent createDashboardContent() {
        JPanel content = new DashboardContentPanel();
        content.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(0, 0, 12, 0);

        constraints.gridy = 0;
        constraints.weighty = 0.15;
        content.add(createSummaryCards(), constraints);

        constraints.gridy = 1;
        constraints.weighty = 0.37;
        content.add(createActivityRow(), constraints);

        constraints.gridy = 2;
        constraints.weighty = 0.24;
        content.add(createQuickActions(), constraints);

        constraints.gridy = 3;
        constraints.weighty = 0.20;
        constraints.insets = new Insets(0, 0, 0, 0);
        content.add(createSystemInfo(), constraints);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(UiTheme.BACKGROUND);
        scroll.getViewport().setBackground(UiTheme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JPanel createSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(summaryCard("Total Criminals", criminalsValue,
                "Registered records", new Color(31, 111, 235)));
        cards.add(summaryCard("Active Cases", activeCasesValue,
                "Open or in investigation", UiTheme.BLUE));
        cards.add(summaryCard("Closed Cases", closedCasesValue,
                "Resolved case records", UiTheme.GREEN));
        cards.add(summaryCard("Case Assignments", assignmentsValue,
                "Linked investigations", UiTheme.WARNING));
        return cards;
    }

    private JPanel createActivityRow() {
        JPanel recent = UiTheme.surfacePanel();
        recent.setLayout(new BorderLayout(0, 8));
        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        recentHeader.add(sectionTitle("Recent Criminal Records"), BorderLayout.WEST);
        JButton viewAll = UiTheme.button("View All Criminals", Color.WHITE);
        viewAll.addActionListener(event -> navigate.accept("criminals"));
        recentHeader.add(viewAll, BorderLayout.EAST);
        recent.add(recentHeader, BorderLayout.NORTH);

        UiTheme.styleTable(recentTable);
        recentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recentContent.add(new JScrollPane(recentTable), "records");
        JPanel empty = new JPanel(new GridBagLayout());
        empty.setOpaque(false);
        JPanel emptyStack = new JPanel(new GridLayout(0, 1, 0, 10));
        emptyStack.setOpaque(false);
        JLabel emptyText = new JLabel("No criminal records available.", SwingConstants.CENTER);
        emptyText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emptyText.setForeground(UiTheme.MUTED);
        JButton addFirst = UiTheme.button("Add First Record", UiTheme.BLUE);
        addFirst.addActionListener(event -> openForm.accept("criminals"));
        JPanel buttonLine = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonLine.setOpaque(false);
        buttonLine.add(addFirst);
        emptyStack.add(emptyText);
        emptyStack.add(buttonLine);
        empty.add(emptyStack);
        recentContent.add(empty, "empty");
        recent.add(recentContent, BorderLayout.CENTER);

        JPanel status = UiTheme.surfacePanel();
        status.setLayout(new BorderLayout(0, 16));
        status.add(sectionTitle("Case Status Overview"), BorderLayout.NORTH);
        JPanel statusRows = new JPanel(new GridLayout(3, 1, 0, 12));
        statusRows.setOpaque(false);
        statusRows.add(statusRow("Open", openBar, openCount));
        statusRows.add(statusRow("Under Investigation", investigatingBar, investigatingCount));
        statusRows.add(statusRow("Closed", closedBar, closedCount));
        status.add(statusRows, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, recent, status);
        split.setResizeWeight(0.62);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        split.setContinuousLayout(true);
        return wrapMinimumHeight(split, 205);
    }

    private JPanel createQuickActions() {
        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 0));
        actions.setOpaque(false);
        actions.add(quickAction("Add New Criminal", "Register a new criminal record", "criminals"));
        actions.add(quickAction("Create New Case", "Add a new case record", "cases"));
        actions.add(quickAction("Create Assignment", "Link a criminal with a case", "assignments"));
        return actions;
    }

    private JPanel createSystemInfo() {
        JPanel info = UiTheme.surfacePanel();
        info.setLayout(new BorderLayout(0, 8));
        info.add(sectionTitle("System Information"), BorderLayout.NORTH);
        JPanel items = new JPanel(new GridLayout(2, 3, 12, 4));
        items.setOpaque(false);
        items.add(infoItem("Storage", "Object Serialization"));
        items.add(infoItem("Criminal file", "criminals.dat"));
        items.add(infoItem("Case file", "cases.dat"));
        items.add(infoItem("Assignment file", "assignments.dat"));
        items.add(infoItem("Last refresh", lastRefresh));
        items.add(infoItem("Data folder", "data/"));
        info.add(items, BorderLayout.CENTER);
        return info;
    }

    private JPanel summaryCard(String title, JLabel value, String description, Color accent) {
        JPanel card = UiTheme.surfacePanel();
        card.setLayout(new BorderLayout(12, 0));
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(5, 1));
        JPanel texts = new JPanel(new GridLayout(0, 1, 0, 3));
        texts.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(UiTheme.MUTED);
        value.setFont(new Font("Segoe UI", Font.BOLD, 28));
        value.setForeground(UiTheme.TEXT);
        JLabel detail = new JLabel(description);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detail.setForeground(UiTheme.MUTED);
        texts.add(label);
        texts.add(value);
        texts.add(detail);
        card.add(accentBar, BorderLayout.WEST);
        card.add(texts, BorderLayout.CENTER);
        card.setMinimumSize(new Dimension(160, 104));
        return card;
    }

    private JPanel quickAction(String title, String description, String page) {
        JPanel card = UiTheme.surfacePanel();
        card.setLayout(new BorderLayout(8, 8));
        JLabel heading = sectionTitle(title);
        JLabel detail = new JLabel(description);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detail.setForeground(UiTheme.MUTED);
        JButton open = UiTheme.button("Open Form", Color.WHITE);
        open.addActionListener(event -> openForm.accept(page));
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.setOpaque(false);
        footer.add(open);
        JPanel text = new JPanel(new GridLayout(0, 1, 0, 5));
        text.setOpaque(false);
        text.add(heading);
        text.add(detail);
        card.add(text, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel statusRow(String title, JProgressBar bar, JLabel count) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        JPanel heading = new JPanel(new BorderLayout(10, 0));
        heading.setOpaque(false);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(UiTheme.TEXT);
        count.setFont(new Font("Segoe UI", Font.BOLD, 13));
        count.setForeground(UiTheme.TEXT);
        heading.add(label, BorderLayout.WEST);
        heading.add(count, BorderLayout.EAST);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        row.add(heading);
        row.add(Box.createRigidArea(new Dimension(0, 6)));
        row.add(bar);
        row.add(Box.createVerticalGlue());
        return row;
    }

    private JPanel infoItem(String label, String value) {
        return infoItem(label, new JLabel(value));
    }

    private JPanel infoItem(String label, JLabel value) {
        JPanel item = new JPanel(new BorderLayout(6, 0));
        item.setOpaque(false);
        JLabel name = new JLabel(label + ":");
        name.setFont(new Font("Segoe UI", Font.BOLD, 12));
        name.setForeground(UiTheme.MUTED);
        value.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        value.setForeground(UiTheme.TEXT);
        item.add(name, BorderLayout.WEST);
        item.add(value, BorderLayout.CENTER);
        return item;
    }

    private void updateRecentRecords(List<Criminal> records) {
        recentModel.setRowCount(0);
        int first = Math.max(0, records.size() - 5);
        for (int index = records.size() - 1; index >= first; index--) {
            Criminal criminal = records.get(index);
            recentModel.addRow(new Object[]{criminal.getCriminalId(), criminal.getName(),
                    criminal.getGender(), criminal.isMostWanted() ? "Yes" : "No",
                    DateUtil.format(criminal.getArrestDate())});
        }
        recentLayout.show(recentContent, records.isEmpty() ? "empty" : "records");
    }

    private void updateStatusRow(int open, int investigating, int closed) {
        int total = Math.max(1, open + investigating + closed);
        openCount.setText(String.valueOf(open));
        investigatingCount.setText(String.valueOf(investigating));
        closedCount.setText(String.valueOf(closed));
        openBar.setMaximum(total);
        investigatingBar.setMaximum(total);
        closedBar.setMaximum(total);
        openBar.setValue(open);
        investigatingBar.setValue(investigating);
        closedBar.setValue(closed);
    }

    private static JProgressBar progressBar(Color color) {
        JProgressBar bar = new JProgressBar(0, 1);
        bar.setValue(0);
        bar.setStringPainted(false);
        bar.setForeground(color);
        bar.setBackground(new Color(232, 237, 243));
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 16));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        return bar;
    }

    private static JLabel sectionTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(UiTheme.NAVY);
        return title;
    }

    private static JPanel wrapMinimumHeight(Component component, int height) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(component, BorderLayout.CENTER);
        panel.setMinimumSize(new Dimension(400, height));
        return panel;
    }

    private static final class DashboardContentPanel extends JPanel implements Scrollable {
        private DashboardContentPanel() {
            super(new GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(18, visibleRect.height - 18);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container parent = getParent();
            return parent instanceof JViewport
                    && ((JViewport) parent).getExtentSize().height >= getPreferredSize().height;
        }
    }
}
