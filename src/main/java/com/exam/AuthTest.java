
package com.exam;

import com.exam.model.User;
import com.exam.service.AuthService;

public class AuthTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        try {
            User user = authService.login(
                    "admin@example.com",
                    "Admin@123"
            );

            if (user != null) {
                System.out.println("Login Successful!");
                System.out.println("Name: " + user.getFullName());
                System.out.println("Role: " + user.getRole());
            } else {
                System.out.println("Invalid email or password.");
            }

        } catch (Exception e) {
            System.out.println("Login failed due to a system error.");
            e.printStackTrace();
        }
    }
}
