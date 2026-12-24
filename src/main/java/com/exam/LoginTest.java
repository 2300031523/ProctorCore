
package com.exam;

import com.exam.model.User;
import com.exam.ui.LoginPanel;

import javax.swing.*;
import java.awt.*;

public class LoginTest {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Online Examination System");

            LoginPanel loginPanel = new LoginPanel(
                    (User user) -> {

                        JOptionPane.showMessageDialog(
                                frame,
                                "Welcome " + user.getFullName()
                                + "\nRole: " + user.getRole()
                        );

                    }
            );

            frame.setContentPane(loginPanel);
            frame.setSize(600, 500);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
