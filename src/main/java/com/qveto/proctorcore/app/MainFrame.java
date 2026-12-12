package com.qveto.proctorcore.app;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import com.qveto.proctorcore.ui.auth.LoginPanel;
import com.qveto.proctorcore.ui.admin.AdminDashboardPanel;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    // Screen route constants used across the entire team
    public static final String SCREEN_LOGIN = "LOGIN";
    public static final String SCREEN_ADMIN_DASHBOARD = "ADMIN_DASHBOARD";
    public static final String SCREEN_STUDENT_DASHBOARD = "STUDENT_DASHBOARD";
    public static final String SCREEN_EXAM_WINDOW = "EXAM_WINDOW";
    public static final String SCREEN_RESULT_SUMMARY = "RESULT_SUMMARY";
    public static final String SCREEN_STUDENT_HISTORY = "STUDENT_HISTORY";

    private final CardLayout cardLayout;
    private final JPanel cardContainer;
    private String currentScreen = SCREEN_LOGIN;
    private AdminDashboardPanel adminDashboardPanel;

    // Session state (will hold Member 1's User object once model/User.java is ready)
    private int currentUserId = -1;
    private String currentUserName = "";
    private String currentUserRole = "";

    public MainFrame() {
        setTitle("ProctorCore — Online Examination System");
        setSize(1050, 720);
        setMinimumSize(new java.awt.Dimension(900, 620));
        setLocationRelativeTo(null); // Center window on screen
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);

        registerScreens();
        setupWindowCloseGuard();

        setLayout(new BorderLayout());
        add(cardContainer, BorderLayout.CENTER);

        // Start on the Login screen
        showScreen(SCREEN_LOGIN);
    }

    /**
     * Registers all application screens into the CardLayout container.
     * Replace placeholder panels with real panels as Days 2–12 progress.
     */
    private void registerScreens() {
        cardContainer.add(new LoginPanel(this), SCREEN_LOGIN);

        adminDashboardPanel = new AdminDashboardPanel(this);
        cardContainer.add(adminDashboardPanel, SCREEN_ADMIN_DASHBOARD);

        // Remaining Member 3 placeholders...
        cardContainer.add(
            createPlaceholderPanel("Student Dashboard (Member 3)", SCREEN_EXAM_WINDOW, SCREEN_LOGIN),
            SCREEN_STUDENT_DASHBOARD
        );
        cardContainer.add(
            createPlaceholderPanel("Timed Exam Window (Member 3)", SCREEN_RESULT_SUMMARY, SCREEN_STUDENT_DASHBOARD),
            SCREEN_EXAM_WINDOW
        );
        cardContainer.add(
            createPlaceholderPanel("Result Summary (Member 3)", SCREEN_STUDENT_HISTORY, SCREEN_STUDENT_DASHBOARD),
            SCREEN_RESULT_SUMMARY
        );
        cardContainer.add(
            createPlaceholderPanel("Student Exam History (Member 3)", SCREEN_STUDENT_DASHBOARD, SCREEN_LOGIN),
            SCREEN_STUDENT_HISTORY
        );
    }

    /**
     * Public navigation method called by any child panel to switch screens.
     */
    public void showScreen(String screenName) {
        // Basic role guard before entering Admin screens
        if (SCREEN_ADMIN_DASHBOARD.equals(screenName) 
                && !currentUserRole.isEmpty() 
                && !"ADMIN".equalsIgnoreCase(currentUserRole)) {
            JOptionPane.showMessageDialog(
                this,
                "Access Denied: Administrator privileges required.",
                "Security Alert",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        this.currentScreen = screenName;
        if (SCREEN_ADMIN_DASHBOARD.equals(screenName) && adminDashboardPanel != null) {
            adminDashboardPanel.refreshHeaderUser();
        }
        cardLayout.show(cardContainer, screenName);
    }

    /**
     * Allows child panels (like Day 2 LoginPanel) to swap in their real JPanel.
     */
    public void registerPanel(String screenName, JPanel panel) {
        cardContainer.add(panel, screenName);
    }

    // --- Session Management Helpers ---

    public void setSession(int userId, String userName, String role) {
        this.currentUserId = userId;
        this.currentUserName = userName;
        this.currentUserRole = role;
    }

    public void clearSession() {
        this.currentUserId = -1;
        this.currentUserName = "";
        this.currentUserRole = "";
        showScreen(SCREEN_LOGIN);
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    public String getCurrentUserName() {
        return currentUserName;
    }

    public String getCurrentUserRole() {
        return currentUserRole;
    }

    // --- Window Close Guard (Foundation for Day 10) ---

    private void setupWindowCloseGuard() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (SCREEN_EXAM_WINDOW.equals(currentScreen)) {
                    int choice = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "An exam is currently in progress. Closing now will submit your current answers.\nAre you sure you want to exit?",
                        "Exam In Progress",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                    if (choice == JOptionPane.YES_OPTION) {
                        // Day 10: Trigger Member 3's auto-submit hook here before closing
                        dispose();
                        System.exit(0);
                    }
                } else {
                    int choice = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "Exit ProctorCore?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (choice == JOptionPane.YES_OPTION) {
                        dispose();
                        System.exit(0);
                    }
                }
            }
        });
    }

    /**
     * Temporary Day 1 helper panel to test CardLayout switching before real panels are built.
     */
    private JPanel createPlaceholderPanel(String title, String nextRoute1, String nextRoute2) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));
        panel.setBackground(new Color(245, 247, 250));

        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 24));
        label.setForeground(new Color(33, 43, 54));

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        navBar.setOpaque(false);

        JButton btn1 = new JButton("Go to: " + nextRoute1);
        btn1.addActionListener(e -> showScreen(nextRoute1));

        JButton btn2 = new JButton("Go to: " + nextRoute2);
        btn2.addActionListener(e -> showScreen(nextRoute2));

        navBar.add(btn1);
        navBar.add(btn2);

        panel.add(label, BorderLayout.CENTER);
        panel.add(navBar, BorderLayout.SOUTH);
        return panel;
    }
}