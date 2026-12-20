
package com.exam;

import com.exam.dao.UserDAO;
import com.exam.model.User;
import com.exam.util.PasswordUtil;

public class SeedUsers {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        try {
            // Create Admin account
            if (!userDAO.emailExists("admin@example.com")) {

                String adminHash =
                        PasswordUtil.hashPassword("Admin@123");

                User admin = new User(
                        "System Administrator",
                        "Admin",
                        "admin@example.com",
                        adminHash,
                        "ADMIN"
                );

                userDAO.createUser(admin);
                System.out.println("Admin account created!");
            } else {
                System.out.println("Admin account already exists.");
            }

            // Create Student account
            if (!userDAO.emailExists("student@example.com")) {

                String studentHash =
                        PasswordUtil.hashPassword("Student@123");

                User student = new User(
                        "Test Student",
                        "Student",
                        "student@example.com",
                        studentHash,
                        "STUDENT"
                );

                userDAO.createUser(student);
                System.out.println("Student account created!");
            } else {
                System.out.println("Student account already exists.");
            }

        } catch (Exception e) {
            System.out.println("Unable to create test accounts.");
            e.printStackTrace();
        }
    }
}
