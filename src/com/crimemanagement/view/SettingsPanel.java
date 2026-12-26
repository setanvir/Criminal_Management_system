package com.crimemanagement.view;

import com.crimemanagement.util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {
    private final Runnable refreshAction;

    public SettingsPanel(Runnable refreshAction) {
        super(new BorderLayout(0, 18));
        this.refreshAction = refreshAction;
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));

        JLabel title = new JLabel("Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(UiTheme.NAVY);
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 14, 0));
        content.setOpaque(false);
        content.add(storageCard());
        content.add(preferencesCard());
        add(content, BorderLayout.CENTER);
    }

    private JPanel storageCard() {
        JPanel card = UiTheme.surfacePanel();
        card.setLayout(new BorderLayout(0, 14));
        card.add(sectionTitle("Local record storage"), BorderLayout.NORTH);
        JPanel details = new JPanel(new GridLayout(0, 1, 0, 11));
        details.setOpaque(false);
        details.add(detail("Storage format", "Java object serialization"));
        details.add(detail("Criminal records", "data/criminals.dat"));
        details.add(detail("Case records", "data/cases.dat"));
        details.add(detail("Assignment records", "data/assignments.dat"));
        details.add(detail("Database", "Not used by this academic project"));
        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private JPanel preferencesCard() {
        JPanel card = UiTheme.surfacePanel();
        card.setLayout(new BorderLayout(0, 14));
        card.add(sectionTitle("Application"), BorderLayout.NORTH);
        JPanel details = new JPanel(new GridLayout(0, 1, 0, 11));
        details.setOpaque(false);
        details.add(detail("Application", "Criminal Management System"));
        details.add(detail("Interface", "Java Swing desktop application"));
        details.add(detail("Access level", "Administrator"));
        JButton refresh = UiTheme.button("Refresh Dashboard Data", UiTheme.BLUE);
        refresh.addActionListener(event -> refreshAction.run());
        JPanel buttonLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonLine.setOpaque(false);
        buttonLine.add(refresh);
        details.add(buttonLine);
        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private JPanel detail(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JLabel key = new JLabel(label);
        key.setFont(new Font("Segoe UI", Font.BOLD, 13));
        key.setForeground(UiTheme.MUTED);
        JLabel text = new JLabel(value);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text.setForeground(UiTheme.TEXT);
        row.add(key, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    private JLabel sectionTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(UiTheme.NAVY);
        return title;
    }
}
