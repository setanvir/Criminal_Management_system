package com.crimemanagement.view;

import com.crimemanagement.util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class FormGrid extends JPanel {
    private int row;
    private int column;
    private final GridBagConstraints constraints = new GridBagConstraints();

    public FormGrid() {
        super(new GridBagLayout());
        setOpaque(false);
        constraints.insets = new Insets(0, 0, 13, 14);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.anchor = GridBagConstraints.NORTHWEST;
    }

    public void addField(String label, JComponent input) {
        JPanel field = new JPanel(new BorderLayout(0, 6));
        field.setOpaque(false);
        JLabel caption = UiTheme.fieldLabel(label);
        caption.setLabelFor(input);
        field.add(caption, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        UiTheme.styleInput(input);

        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = 1;
        add(field, constraints);
        nextCell();
    }

    public void addWideField(String label, JComponent input) {
        if (column != 0) {
            row++;
            column = 0;
        }
        JPanel field = new JPanel(new BorderLayout(0, 6));
        field.setOpaque(false);
        JLabel caption = UiTheme.fieldLabel(label);
        caption.setLabelFor(input);
        field.add(caption, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        UiTheme.styleInput(input);
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        add(field, constraints);
        row++;
        column = 0;
    }

    private void nextCell() {
        if (column == 0) column = 1;
        else {
            column = 0;
            row++;
        }
    }
}
