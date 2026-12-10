package com.qveto.proctorcore.ui.auth;

import com.qveto.proctorcore.app.MainFrame;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final MainFrame mainFrame;
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JCheckBox showPasswordCheckBox;
    private final JButton loginButton;
    private final JLabel statusLabel;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new GridBagLayout());
        setBackground(new Color(240, 244, 248));

        // Centered white login card
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(216, 222, 232), 1),
            BorderFactory.createEmptyBorder(32, 38, 32, 38)
        ));
        cardPanel.setPreferredSize(new Dimension(420, 390));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Title
        JLabel titleLabel = new JLabel("ProctorCore", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(new Color(25, 42, 86));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        cardPanel.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Sign in to your examination portal", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 22, 0);
        cardPanel.add(subtitleLabel, gbc);

        // Email Label
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        emailLabel.setForeground(new Color(51, 65, 85));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(emailLabel, gbc);

        // Email Field
        emailField = new JTextField();
        emailField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        emailField.setPreferredSize(new Dimension(320, 36));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        cardPanel.add(emailField, gbc);

        // Password Label
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        passwordLabel.setForeground(new Color(51, 65, 85));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(passwordLabel, gbc);

        // Password Field
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(320, 36));
        char defaultEchoChar = passwordField.getEchoChar();
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 6, 0);
        cardPanel.add(passwordField, gbc);

        // Show Password Checkbox
        showPasswordCheckBox = new JCheckBox("Show password");
        showPasswordCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        showPasswordCheckBox.setBackground(Color.WHITE);
        showPasswordCheckBox.setForeground(new Color(71, 85, 105));
        showPasswordCheckBox.addActionListener(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(defaultEchoChar);
            }
        });
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 16, 0);
        cardPanel.add(showPasswordCheckBox, gbc);

        // Login Button
        loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginButton.setBackground(new Color(37, 99, 235));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(320, 40));
        loginButton.addActionListener(e -> handleLogin());
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(loginButton, gbc);

        // Inline error/status feedback label
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(220, 38, 38));
        gbc.gridy = 8;
        gbc.insets = new Insets(2, 0, 0, 0);
        cardPanel.add(statusLabel, gbc);

        // Allow pressing Enter inside email or password fields to trigger login
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        emailField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);

        add(cardPanel);
    }

    private void handleLogin() {
        String email = emailField.getText().trim().toLowerCase();
        String password = new String(passwordField.getPassword());

        // 1. Client-side input validation
        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both email and password.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            statusLabel.setText("Please enter a valid email address.");
            return;
        }

        statusLabel.setText(" ");
        loginButton.setEnabled(false);

        try {
            authenticateAndRoute(email, password);
        } finally {
            loginButton.setEnabled(true);
        }
    }

    /**
     * Day 2 Mock Authentication.
     * On Day 6, replace the body of this method with Member 1's AuthService.login(email, password).
     */
    private void authenticateAndRoute(String email, String password) {
        if ("admin@proctorcore.com".equals(email) && "admin123".equals(password)) {
            mainFrame.setSession(1, "System Admin", "ADMIN");
            clearFields();
            mainFrame.showScreen(MainFrame.SCREEN_ADMIN_DASHBOARD);
        } else if ("student@proctorcore.com".equals(email) && "student123".equals(password)) {
            mainFrame.setSession(2, "Demo Student", "STUDENT");
            clearFields();
            mainFrame.showScreen(MainFrame.SCREEN_STUDENT_DASHBOARD);
        } else {
            statusLabel.setText("Invalid email or password.");
            JOptionPane.showMessageDialog(
                this,
                "Invalid credentials.\n\nDay 2 Test Accounts:\n• Admin: admin@proctorcore.com / admin123\n• Student: student@proctorcore.com / student123",
                "Authentication Failed",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Resets form inputs whenever a user logs in or logs out.
     */
    public void clearFields() {
        emailField.setText("");
        passwordField.setText("");
        showPasswordCheckBox.setSelected(false);
        statusLabel.setText(" ");
    }
}