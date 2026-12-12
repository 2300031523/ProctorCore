package com.qveto.proctorcore.ui.admin;

import com.qveto.proctorcore.app.MainFrame;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class AdminDashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Sub-screen route constants inside the Admin workspace
    public static final String TAB_QUESTIONS = "ADMIN_QUESTIONS";
    public static final String TAB_EXAMS = "ADMIN_EXAMS";
    public static final String TAB_RESULTS = "ADMIN_RESULTS";

    private final MainFrame mainFrame;
    private final CardLayout contentCardLayout;
    private final JPanel contentContainer;
    private final JLabel welcomeLabel;
    private final Map<String, JButton> navButtons = new HashMap<>();

    // Colors matching LoginPanel
    private static final Color SIDEBAR_BG = new Color(25, 42, 86);
    private static final Color NAV_IDLE_BG = new Color(34, 56, 112);
    private static final Color NAV_ACTIVE_BG = new Color(37, 99, 235);
    private static final Color LOGOUT_BG = new Color(185, 28, 28);

    public AdminDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(240, 244, 248));

        // 1. Left Navigation Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // 2. Right Side: Top Header + Nested CardLayout Workspace
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(new Color(240, 244, 248));

        // Top Header Bar
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.WHITE);
        topHeader.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(216, 222, 232)),
            new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel portalTitle = new JLabel("Administrator Control Panel");
        portalTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        portalTitle.setForeground(new Color(30, 41, 59));

        welcomeLabel = new JLabel("Logged in as: Admin");
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        welcomeLabel.setForeground(new Color(100, 116, 139));

        topHeader.add(portalTitle, BorderLayout.WEST);
        topHeader.add(welcomeLabel, BorderLayout.EAST);
        rightWrapper.add(topHeader, BorderLayout.NORTH);

        // Center Content Area (Nested CardLayout)
        contentCardLayout = new CardLayout();
        contentContainer = new JPanel(contentCardLayout);
        contentContainer.setBorder(new EmptyBorder(18, 18, 18, 18));
        contentContainer.setBackground(new Color(240, 244, 248));

        registerAdminViews();
        rightWrapper.add(contentContainer, BorderLayout.CENTER);

        add(rightWrapper, BorderLayout.CENTER);

        // Default active tab
        switchAdminTab(TAB_QUESTIONS);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        // Brand Header
        JLabel brandLabel = new JLabel("ProctorCore");
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleBadge = new JLabel("ADMIN PORTAL");
        roleBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        roleBadge.setForeground(new Color(147, 197, 253));
        roleBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brandLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(roleBadge);
        sidebar.add(Box.createRigidArea(new Dimension(0, 32)));

        // Navigation Buttons
        JButton questionsBtn = createNavButton("Question Bank", TAB_QUESTIONS);
        JButton examsBtn = createNavButton("Create & Manage Exams", TAB_EXAMS);
        JButton resultsBtn = createNavButton("Student Results", TAB_RESULTS);

        navButtons.put(TAB_QUESTIONS, questionsBtn);
        navButtons.put(TAB_EXAMS, examsBtn);
        navButtons.put(TAB_RESULTS, resultsBtn);

        sidebar.add(questionsBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(examsBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(resultsBtn);

        // Push Logout button to the bottom
        sidebar.add(Box.createVerticalGlue());

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(LOGOUT_BG);
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> handleLogout());

        sidebar.add(logoutBtn);
        return sidebar;
    }

    private JButton createNavButton(String text, String targetTab) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(NAV_IDLE_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> switchAdminTab(targetTab));
        return btn;
    }

    /**
     * Registers the 3 Admin sub-panels.
     * Days 4, 5, and 9 will replace these placeholders with real JPanels.
     */
    private void registerAdminViews() {
        contentContainer.add(
            createSubPlaceholder("Question Bank Manager (Day 4)", "Add, edit, and delete MCQs here."),
            TAB_QUESTIONS
        );
        contentContainer.add(
            createSubPlaceholder("Exam Builder (Day 5)", "Configure exam duration, total marks, and attach questions."),
            TAB_EXAMS
        );
        contentContainer.add(
            createSubPlaceholder("Student Results & Analytics (Day 9)", "Inspect student scores, status, and filter attempts."),
            TAB_RESULTS
        );
    }

    /**
     * Allows Days 4, 5, and 9 panels to swap themselves into this dashboard.
     */
    public void registerSubPanel(String tabKey, JPanel panel) {
        contentContainer.add(panel, tabKey);
    }

    public void switchAdminTab(String tabKey) {
        contentCardLayout.show(contentContainer, tabKey);

        // Highlight active sidebar button
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            if (entry.getKey().equals(tabKey)) {
                entry.getValue().setBackground(NAV_ACTIVE_BG);
            } else {
                entry.getValue().setBackground(NAV_IDLE_BG);
            }
        }
    }

    /**
     * Refreshes the top-right admin name label whenever an admin logs in.
     */
    public void refreshHeaderUser() {
        String name = mainFrame.getCurrentUserName();
        welcomeLabel.setText("Logged in as: " + (name == null || name.isEmpty() ? "Admin" : name));
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out of the Admin Portal?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            mainFrame.clearSession();
        }
    }

    private JPanel createSubPlaceholder(String heading, String description) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(216, 222, 232), 1));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Color.WHITE);

        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(30, 41, 59));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel(description);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        desc.setForeground(new Color(100, 116, 139));
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(title);
        inner.add(Box.createRigidArea(new Dimension(0, 8)));
        inner.add(desc);

        card.add(inner);
        return card;
    }
}