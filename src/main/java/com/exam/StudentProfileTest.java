
package com.exam;

import com.exam.model.User;
import com.exam.service.AuthService;
import com.exam.ui.StudentProfilePanel;

import javax.swing.*;

public class StudentProfileTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        try {
            User student = authService.login(
                    "student@example.com",
                    "Student@123"
            );

            if (student == null) {
                System.out.println("Student login failed.");
                return;
            }

            SwingUtilities.invokeLater(() -> {

                JFrame frame = new JFrame("Student Profile");

                StudentProfilePanel panel =
                        new StudentProfilePanel(student);

                frame.setContentPane(panel);
                frame.setSize(600, 550);
                frame.setLocationRelativeTo(null);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setVisible(true);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
