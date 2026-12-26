package com.crimemanagement.ui;

import com.crimemanagement.view.MainFrame;

import javax.swing.*;
import java.awt.*;

public final class MainApp {
    private static boolean login() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        panel.add(new JLabel("Username:"));
        panel.add(username);
        panel.add(new JLabel("Password:"));
        panel.add(password);

        int answer = JOptionPane.showConfirmDialog(null, panel,
                "Administrator Login", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return false;
        return "admin".equals(username.getText().trim())
                && "password".equals(new String(password.getPassword()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            if (!login()) {
                JOptionPane.showMessageDialog(null,
                        "Login cancelled or credentials invalid.",
                        "Access denied", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            MainFrame app = new MainFrame();
            app.setVisible(true);
        });
    }
}
