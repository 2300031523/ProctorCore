
package com.exam.service;

import com.exam.dao.UserDAO;
import com.exam.model.User;
import com.exam.util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // Authenticate a user using email and password
    public User login(String email, String password) throws SQLException {

        if (email == null || email.isBlank()
                || password == null || password.isEmpty()) {
            return null;
        }

        String normalizedEmail = email.trim().toLowerCase();

        User user = userDAO.findByEmail(normalizedEmail);

        if (user == null) {
            return null;
        }

        boolean passwordMatches = PasswordUtil.verifyPassword(
                password,
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            return null;
        }

        // Do not expose the password hash to the UI
        user.setPasswordHash(null);

        return user;
    }

    // Update student profile
    public boolean updateProfile(User user, String fullName,
                                 String displayName) throws SQLException {

        if (user == null || !"STUDENT".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only students can update their profile."
            );
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name cannot be empty."
            );
        }

        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException(
                    "Display name cannot be empty."
            );
        }

        user.setFullName(fullName.trim());
        user.setDisplayName(displayName.trim());

        return userDAO.updateProfile(user);
    }

}
