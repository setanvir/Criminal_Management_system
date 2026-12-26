package com.crimemanagement.util;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class UiTheme {
    public static final Color NAVY = new Color(20, 43, 74);
    public static final Color BLUE = new Color(31, 111, 235);
    public static final Color BACKGROUND = new Color(244, 246, 248);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(107, 114, 128);
    public static final Color BORDER = new Color(217, 224, 231);
    public static final Color GREEN = new Color(46, 157, 98);
    public static final Color WARNING = new Color(217, 145, 34);
    public static final Color RED = new Color(199, 62, 62);

    private UiTheme() {}

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setSelectionBackground(new Color(220, 234, 251));
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setForeground(NAVY);
        header.setBackground(new Color(235, 241, 248));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                Component component = super.getTableCellRendererComponent(
                        source, value, selected, focused, row, column);
                if (!selected) {
                    component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 9, 0, 9));
                return component;
            }
        };
        for (int column = 0; column < table.getColumnCount(); column++) {
            table.getColumnModel().getColumn(column).setCellRenderer(renderer);
        }
    }

    public static JButton button(String title, Color background) {
        boolean secondary = background.equals(Color.WHITE);
        Color foreground = secondary ? TEXT : Color.WHITE;
        Color borderColor = secondary ? BLUE : background;
        Color hoverColor = secondary ? new Color(239, 245, 255) : background.darker();
        JButton button = new StyledButton(title, background, hoverColor);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new RoundedBorder(borderColor, 8, secondary));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        int preferredWidth = button.getPreferredSize().width;
        int paddedTextWidth = button.getFontMetrics(button.getFont()).stringWidth(title) + 36;
        button.setPreferredSize(new Dimension(Math.max(preferredWidth, paddedTextWidth), 40));
        return button;
    }

    public static JLabel fieldLabel(String label) {
        JLabel result = new JLabel(label);
        result.setFont(new Font("Segoe UI", Font.BOLD, 13));
        result.setForeground(MUTED);
        return result;
    }

    public static void styleInput(JComponent input) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        input.setForeground(TEXT);
        if (input instanceof JTextField || input instanceof JComboBox<?>) {
            input.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(7, 9, 7, 9)));
            input.setBackground(Color.WHITE);
        }
    }

    public static JPanel surfacePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    private static final class StyledButton extends JButton {
        private final Color normal;
        private final Color hover;
        private boolean hovered;

        private StyledButton(String text, Color normal, Color hover) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            setBackground(normal);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(true);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override public void mouseExited(java.awt.event.MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D copy = (Graphics2D) graphics.create();
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            copy.setColor(hovered ? hover : normal);
            copy.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
            copy.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final boolean draw;

        private RoundedBorder(Color color, int radius, boolean draw) {
            this.color = color;
            this.radius = radius;
            this.draw = draw;
        }

        @Override
        public Insets getBorderInsets(Component component) {
            return new Insets(8, 14, 8, 14);
        }

        @Override
        public void paintBorder(Component component, Graphics graphics,
                                int x, int y, int width, int height) {
            if (!draw) return;
            Graphics2D copy = (Graphics2D) graphics.create();
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            copy.setColor(color);
            copy.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            copy.dispose();
        }
    }
}
