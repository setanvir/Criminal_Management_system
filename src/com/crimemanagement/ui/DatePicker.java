package com.crimemanagement.ui;

import com.crimemanagement.model.Date;
import com.crimemanagement.util.DateUtil;
import com.crimemanagement.util.UiTheme;

import javax.swing.*;
import javax.swing.SpinnerDateModel;
import java.awt.*;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class DatePicker extends JPanel {
    private final JSpinner dateSpinner;
    private final JCheckBox noDate;
    private final JButton calendarButton;
    private final boolean optional;

    public DatePicker() {
        this(false);
    }

    public DatePicker(boolean optional) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 0));
        this.optional = optional;

        Calendar start = new GregorianCalendar(1900, Calendar.JANUARY, 1);
        Calendar end = new GregorianCalendar(2100, Calendar.DECEMBER, 31);
        Calendar today = Calendar.getInstance();
        SpinnerDateModel model = new SpinnerDateModel(
                today.getTime(), start.getTime(), end.getTime(), Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(model);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy"));
        dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateSpinner.getAccessibleContext().setAccessibleName("Date picker");
        add(dateSpinner);

        calendarButton = new JButton("Calendar");
        calendarButton.setToolTipText("Choose a date from a calendar");
        calendarButton.getAccessibleContext().setAccessibleName("Open calendar date picker");
        calendarButton.addActionListener(event -> showCalendar());
        add(calendarButton);

        noDate = new JCheckBox("Not set");
        noDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        noDate.setBackground(getBackground());
        noDate.setVisible(optional);
        noDate.addActionListener(event -> {
            boolean enabled = !noDate.isSelected();
            dateSpinner.setEnabled(enabled);
            calendarButton.setEnabled(enabled);
        });
        add(noDate);

        setDate(Date.today());
    }

    public Date getDate() {
        if (optional && noDate.isSelected()) return null;
        java.util.Date selected = (java.util.Date) dateSpinner.getValue();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(selected);
        return new Date(calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.YEAR));
    }

    public void setDate(Date value) {
        if (value == null) {
            if (optional) {
                noDate.setSelected(true);
                dateSpinner.setEnabled(false);
            }
            return;
        }
        if (optional) {
            noDate.setSelected(false);
            dateSpinner.setEnabled(true);
        }
        dateSpinner.setValue(java.sql.Date.valueOf(DateUtil.toLocalDate(value)));
    }

    private void showCalendar() {
        Calendar selected = Calendar.getInstance();
        selected.setTime((java.util.Date) dateSpinner.getValue());
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Choose a date", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JComboBox<String> monthBox = new JComboBox<String>();
        String[] monthNames = new java.text.DateFormatSymbols().getMonths();
        for (int month = 0; month < 12; month++) monthBox.addItem(monthNames[month]);
        monthBox.setSelectedIndex(selected.get(Calendar.MONTH));

        JComboBox<Integer> yearBox = new JComboBox<Integer>();
        for (int year = 1900; year <= 2100; year++) yearBox.addItem(year);
        yearBox.setSelectedItem(selected.get(Calendar.YEAR));

        JPanel calendarGrid = new JPanel(new GridLayout(0, 7, 4, 4));
        JPanel chooser = new JPanel(new BorderLayout(8, 10));
        chooser.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel monthYear = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        monthYear.add(monthBox);
        monthYear.add(yearBox);
        chooser.add(monthYear, BorderLayout.NORTH);
        chooser.add(calendarGrid, BorderLayout.CENTER);

        Runnable refreshCalendar = () -> {
            calendarGrid.removeAll();
            String[] weekdays = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
            for (String weekday : weekdays) {
                JLabel heading = new JLabel(weekday, SwingConstants.CENTER);
                heading.setFont(new Font("Segoe UI", Font.BOLD, 11));
                calendarGrid.add(heading);
            }
            Calendar first = new GregorianCalendar(
                    (Integer) yearBox.getSelectedItem(), monthBox.getSelectedIndex(), 1);
            int leadingDays = first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
            for (int blank = 0; blank < leadingDays; blank++) calendarGrid.add(new JLabel(""));
            int daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH);
            for (int day = 1; day <= daysInMonth; day++) {
                final int selectedDay = day;
                JButton dayButton = new JButton(String.valueOf(day));
                dayButton.setFocusPainted(false);
                dayButton.addActionListener(event -> {
                    Calendar chosen = new GregorianCalendar(
                            (Integer) yearBox.getSelectedItem(),
                            monthBox.getSelectedIndex(), selectedDay);
                    dateSpinner.setValue(chosen.getTime());
                    dialog.dispose();
                });
                calendarGrid.add(dayButton);
            }
            calendarGrid.revalidate();
            calendarGrid.repaint();
        };
        monthBox.addActionListener(event -> refreshCalendar.run());
        yearBox.addActionListener(event -> refreshCalendar.run());
        refreshCalendar.run();
        dialog.setContentPane(chooser);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
