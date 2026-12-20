
package com.exam.ui;

import com.exam.model.User;
import com.exam.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class StudentProfilePanel extends JPanel {

    private final User user;
    private final AuthService authService;

    private JTextField fullNameField;
    private JTextField displayNameField;
    private JLabel emailLabel;
    private JLabel messageLabel;
    private JButton saveButton;

    public StudentProfilePanel(User user) {

        if (user == null || !"STUDENT".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Student profile is available only to students."
            );
        }

        this.user = user;
        this.authService = new AuthService();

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

        JLabel title = new JLabel("STUDENT PROFILE");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 0;
        formPanel.add(title, gbc);

        // Full name
        gbc.gridy = 1;
        formPanel.add(new JLabel("Full Name"), gbc);

        fullNameField = new JTextField(user.getFullName(), 25);
        gbc.gridy = 2;
        formPanel.add(fullNameField, gbc);

        // Display name
        gbc.gridy = 3;
        formPanel.add(new JLabel("Display Name"), gbc);

        displayNameField = new JTextField(user.getDisplayName(), 25);
        gbc.gridy = 4;
        formPanel.add(displayNameField, gbc);

        // Email (read-only)
        gbc.gridy = 5;
        formPanel.add(new JLabel("Email Address"), gbc);

        emailLabel = new JLabel(user.getEmail());
        emailLabel.setForeground(Color.GRAY);

        gbc.gridy = 6;
        formPanel.add(emailLabel, gbc);

        // Save button
        saveButton = new JButton("SAVE PROFILE");
        saveButton.setBackground(new Color(37, 99, 235));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);

        gbc.gridy = 7;
        formPanel.add(saveButton, gbc);

        // Status message
        messageLabel = new JLabel(" ");
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 8;
        formPanel.add(messageLabel, gbc);

        add(formPanel);

        saveButton.addActionListener(e -> saveProfile());
    }

    private void saveProfile() {

        String fullName = fullNameField.getText().trim();
        String displayName = displayNameField.getText().trim();

        if (fullName.isEmpty() || displayName.isEmpty()) {
            showMessage(
                    "Please fill in all required fields.",
                    Color.RED
            );
            return;
        }

        saveButton.setEnabled(false);
        messageLabel.setText("Saving profile...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {

            @Override
            protected Boolean doInBackground() throws SQLException {
                return authService.updateProfile(
                        user,
                        fullName,
                        displayName
                );
            }

            @Override
            protected void done() {

                saveButton.setEnabled(true);

                try {
                    if (get()) {
                        fullNameField.setText(user.getFullName());
                        displayNameField.setText(user.getDisplayName());

                        showMessage(
                                "Profile updated successfully!",
                                new Color(22, 163, 74)
                        );
                    } else {
                        showMessage(
                                "No profile changes were saved.",
                                Color.RED
                        );
                    }

                } catch (Exception ex) {
                    showMessage(
                            "Unable to update profile.",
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
