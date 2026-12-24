
package com.exam.ui;

import com.exam.model.User;
import com.exam.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {

    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel messageLabel;

    public LoginPanel(Consumer<User> onLoginSuccess) {

        this.authService = new AuthService();
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new GridBagLayout());
        setBackground(new Color(240, 244, 248));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1;

        // Application title
        JLabel title = new JLabel("ONLINE EXAMINATION SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 0;
        formPanel.add(title, gbc);

        // Subtitle
        JLabel subtitle = new JLabel("Login to continue");
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 1;
        formPanel.add(subtitle, gbc);

        // Email label
        gbc.gridy = 2;
        formPanel.add(new JLabel("Email Address"), gbc);

        // Email input
        emailField = new JTextField(25);
        gbc.gridy = 3;
        formPanel.add(emailField, gbc);

        // Password label
        gbc.gridy = 4;
        formPanel.add(new JLabel("Password"), gbc);

        // Password input
        passwordField = new JPasswordField(25);
        gbc.gridy = 5;
        formPanel.add(passwordField, gbc);

        // Login button
        loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(37, 99, 235));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        gbc.gridy = 6;
        formPanel.add(loginButton, gbc);

        // Message label
        messageLabel = new JLabel(" ");
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 7;
        formPanel.add(messageLabel, gbc);

        add(formPanel);

        loginButton.addActionListener(e -> authenticateUser());

        passwordField.addActionListener(e -> authenticateUser());
    }

    private void authenticateUser() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            showMessage("Please enter email and password.", Color.RED);
            return;
        }

        loginButton.setEnabled(false);
        messageLabel.setText("Checking credentials...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {

            @Override
            protected User doInBackground() throws SQLException {
                return authService.login(email, password);
            }

            @Override
            protected void done() {

                loginButton.setEnabled(true);
                passwordField.setText("");

                try {
                    User user = get();

                    if (user == null) {
                        showMessage(
                                "Invalid email or password.",
                                Color.RED
                        );
                    } else {
                        showMessage(
                                "Login successful!",
                                new Color(22, 163, 74)
                        );

                        onLoginSuccess.accept(user);
                    }

                } catch (Exception ex) {
                    showMessage(
                            "Unable to connect to the database.",
                            Color.RED
                    );

                    ex.printStackTrace();
                }
            }
        };

        worker.execute();
    }

    private void showMessage(String message, Color color) {
        messageLabel.setForeground(color);
        messageLabel.setText(message);
    }
}
