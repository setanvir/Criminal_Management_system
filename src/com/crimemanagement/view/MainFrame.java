package com.crimemanagement.view;

import com.crimemanagement.controller.AssignmentController;
import com.crimemanagement.controller.CaseController;
import com.crimemanagement.controller.CriminalController;
import com.crimemanagement.repository.AssignmentFileManager;
import com.crimemanagement.repository.CaseFileManager;
import com.crimemanagement.repository.CriminalFileManager;
import com.crimemanagement.util.UiTheme;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CriminalFileManager criminalFiles = new CriminalFileManager();
    private final CaseFileManager caseFiles = new CaseFileManager();
    private final AssignmentFileManager assignmentFiles = new AssignmentFileManager();
    private final CriminalController criminalController =
            new CriminalController(criminalFiles, assignmentFiles);
    private final CaseController caseController = new CaseController(caseFiles, assignmentFiles);
    private final AssignmentController assignmentController =
            new AssignmentController(assignmentFiles, criminalFiles, caseFiles);
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final Map<String, NavigationButton> navigationButtons =
            new LinkedHashMap<String, NavigationButton>();
    private final JLabel statusText = new JLabel("Ready");
    private final JLabel refreshText = new JLabel("Local serialized records");
    private final DashboardPanel dashboard = new DashboardPanel(
            criminalFiles, caseFiles, assignmentFiles,
            this::navigateTo, this::openNewForm);
    private final CriminalPanel criminalPanel =
            new CriminalPanel(criminalController, this::refreshViews);
    private final CasePanel casePanel = new CasePanel(caseController, this::refreshViews);
    private final AssignmentPanel assignmentPanel =
            new AssignmentPanel(assignmentController, this::refreshViews);
    private final ReportsPanel reportsPanel =
            new ReportsPanel(criminalFiles, caseFiles, assignmentFiles);
    private final SettingsPanel settingsPanel = new SettingsPanel(this::refreshViews);

    public MainFrame() {
        super("Criminal Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        pages.setBackground(UiTheme.BACKGROUND);
        pages.add(dashboard, "dashboard");
        pages.add(criminalPanel, "criminals");
        pages.add(casePanel, "cases");
        pages.add(assignmentPanel, "assignments");
        pages.add(reportsPanel, "reports");
        pages.add(settingsPanel, "settings");

        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(UiTheme.BACKGROUND);
        workspace.add(createHeader(), BorderLayout.NORTH);
        workspace.add(pages, BorderLayout.CENTER);

        JPanel application = new JPanel(new BorderLayout());
        application.add(createSidebar(), BorderLayout.WEST);
        application.add(workspace, BorderLayout.CENTER);
        application.add(createStatusBar(), BorderLayout.SOUTH);
        setContentPane(application);
        setJMenuBar(createMenuBar());
        navigateTo("dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        JLabel title = new JLabel("Criminal Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.NAVY);
        header.add(title, BorderLayout.WEST);

        JPanel profile = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        profile.setOpaque(false);
        JLabel date = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        date.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        date.setForeground(UiTheme.TEXT);
        JLabel administrator = new JLabel("Administrator");
        administrator.setFont(new Font("Segoe UI", Font.BOLD, 13));
        administrator.setForeground(UiTheme.NAVY);
        administrator.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        profile.add(date);
        profile.add(administrator);
        header.add(profile, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 14));
        sidebar.setPreferredSize(new Dimension(220, 1));
        sidebar.setBackground(UiTheme.NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 14, 12));

        JPanel brand = new JPanel(new GridBagLayout());
        brand.setOpaque(false);
        JLabel logo = new JLabel(loadLogoIcon(68));
        logo.setToolTipText("Criminal Management System");
        logo.getAccessibleContext().setAccessibleName("Criminal Management System logo");
        brand.add(logo);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        JLabel section = new JLabel("MAIN MENU");
        section.setFont(new Font("Segoe UI", Font.BOLD, 12));
        section.setForeground(new Color(181, 200, 224));
        section.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 0));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(section);
        addNavigation(menu, "Dashboard", "dashboard");
        addNavigation(menu, "Criminal Records", "criminals");
        addNavigation(menu, "Case Records", "cases");
        addNavigation(menu, "Case Assignments", "assignments");
        addNavigation(menu, "Reports", "reports");
        addNavigation(menu, "Settings", "settings");
        sidebar.add(menu, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(73, 95, 123));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        footer.add(separator);
        footer.add(Box.createRigidArea(new Dimension(0, 10)));
        addNavigation(footer, "About", "about");
        NavigationButton exit = new NavigationButton("Exit");
        exit.setAlignmentX(Component.LEFT_ALIGNMENT);
        exit.addActionListener(event -> requestExit());
        footer.add(exit);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavigation(JPanel parent, String label, String page) {
        NavigationButton button = new NavigationButton(label);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (!"about".equals(page)) {
            navigationButtons.put(page, button);
            button.addActionListener(event -> navigateTo(page));
        } else {
            button.addActionListener(event -> showAbout());
        }
        parent.add(button);
        parent.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Color.WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER));

        JMenu file = menu("File");
        addNewMenuItem(file, "New Criminal", "criminals", KeyEvent.VK_1);
        addNewMenuItem(file, "New Case", "cases", KeyEvent.VK_2);
        addNewMenuItem(file, "New Assignment", "assignments", KeyEvent.VK_3);
        file.addSeparator();
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(event -> requestExit());
        file.add(exit);
        menuBar.add(file);

        JMenu records = menu("Records");
        addNavigationItem(records, "Criminal Records", "criminals");
        addNavigationItem(records, "Case Records", "cases");
        addNavigationItem(records, "Case Assignments", "assignments");
        menuBar.add(records);

        JMenu reports = menu("Reports");
        JMenuItem criminalReport = new JMenuItem("Criminal Report");
        criminalReport.addActionListener(event -> {
            navigateTo("reports");
            reportsPanel.showCriminalReport();
        });
        reports.add(criminalReport);
        JMenuItem caseReport = new JMenuItem("Case Report");
        caseReport.addActionListener(event -> {
            navigateTo("reports");
            reportsPanel.showCaseReport();
        });
        reports.add(caseReport);
        menuBar.add(reports);

        JMenu help = menu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(event -> showAbout());
        help.add(about);
        menuBar.add(help);
        return menuBar;
    }

    private JMenu menu(String title) {
        JMenu menu = new JMenu(title);
        menu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menu.setForeground(UiTheme.TEXT);
        return menu;
    }

    private void addNewMenuItem(JMenu menu, String label, String page, int key) {
        JMenuItem item = new JMenuItem(label);
        item.setAccelerator(KeyStroke.getKeyStroke(key, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        item.addActionListener(event -> openNewForm(page));
        menu.add(item);
    }

    private void addNavigationItem(JMenu menu, String label, String page) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(event -> navigateTo(page));
        menu.add(item);
    }

    private JPanel createStatusBar() {
        JPanel status = new JPanel(new BorderLayout(12, 0));
        status.setBackground(Color.WHITE);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)));
        statusText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusText.setForeground(UiTheme.TEXT);
        refreshText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        refreshText.setForeground(UiTheme.MUTED);
        status.add(statusText, BorderLayout.WEST);
        status.add(refreshText, BorderLayout.EAST);
        return status;
    }

    private void navigateTo(String page) {
        pageLayout.show(pages, page);
        for (Map.Entry<String, NavigationButton> entry : navigationButtons.entrySet()) {
            entry.getValue().setCurrentPage(entry.getKey().equals(page));
        }
        if ("dashboard".equals(page)) dashboard.refreshCounts();
        else if ("criminals".equals(page)) criminalPanel.refresh();
        else if ("cases".equals(page)) casePanel.refresh();
        else if ("assignments".equals(page)) assignmentPanel.refresh();
        else if ("reports".equals(page)) reportsPanel.refresh();
        statusText.setText("Viewing " + pageLabel(page));
    }

    private String pageLabel(String page) {
        if ("dashboard".equals(page)) return "Dashboard";
        if ("criminals".equals(page)) return "Criminal Records";
        if ("cases".equals(page)) return "Case Records";
        if ("assignments".equals(page)) return "Case Assignments";
        if ("reports".equals(page)) return "Reports";
        return "Settings";
    }

    private void openNewForm(String page) {
        navigateTo(page);
        if ("criminals".equals(page)) criminalPanel.prepareNewRecord();
        else if ("cases".equals(page)) casePanel.prepareNewRecord();
        else if ("assignments".equals(page)) assignmentPanel.prepareNewRecord();
    }

    private void refreshViews() {
        criminalPanel.refresh();
        casePanel.refresh();
        assignmentPanel.refresh();
        dashboard.refreshCounts();
        reportsPanel.refresh();
        statusText.setText("Records refreshed");
        refreshText.setText("Last refreshed " + LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "Criminal Management System\nJava Swing academic desktop application\n"
                        + "Records are stored locally using object serialization.",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void requestExit() {
        int answer = JOptionPane.showConfirmDialog(this, "Exit the application?",
                "Confirm exit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) dispose();
    }

    private static ImageIcon loadLogoIcon(int size) {
        URL resource = MainFrame.class.getResource(
                "/com/crimemanagement/assets/criminal-management-system-logo.png");
        if (resource == null) {
            throw new IllegalStateException("Criminal management system logo is missing from the application.");
        }
        try {
            BufferedImage source = ImageIO.read(resource);
            if (source == null) {
                throw new IOException("Unsupported or invalid image format.");
            }
            BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = scaled.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            double scale = Math.min((double) size / source.getWidth(),
                    (double) size / source.getHeight());
            int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
            int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
            int x = (size - width) / 2;
            int y = (size - height) / 2;
            graphics.drawImage(source, x, y, width, height, null);
            graphics.dispose();
            return new ImageIcon(scaled);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the criminal management system logo.", exception);
        }
    }

    private static final class NavigationButton extends JButton {
        private boolean selected;
        private boolean hovered;

        private NavigationButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            setForeground(new Color(238, 243, 250));
            setBackground(UiTheme.NAVY);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 10));
            setPreferredSize(new Dimension(196, 44));
            setMinimumSize(new Dimension(196, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent event) {
                    hovered = true;
                    updateStyle();
                }

                @Override public void mouseExited(java.awt.event.MouseEvent event) {
                    hovered = false;
                    updateStyle();
                }
            });
        }

        private void setCurrentPage(boolean selected) {
            this.selected = selected;
            updateStyle();
        }

        private void updateStyle() {
            Color background = selected ? UiTheme.BLUE
                    : hovered ? new Color(35, 61, 94) : UiTheme.NAVY;
            setBackground(background);
            setForeground(Color.WHITE);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D copy = (Graphics2D) graphics.create();
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            copy.setColor(getBackground());
            copy.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
            if (selected) {
                copy.setColor(new Color(141, 190, 255));
                copy.fillRoundRect(0, 0, 4, getHeight() - 1, 4, 4);
            }
            copy.dispose();
            super.paintComponent(graphics);
        }
    }
}
