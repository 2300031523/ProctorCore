
package com.exam.service;

import com.exam.dao.UserDAO;
import com.exam.model.User;
import com.exam.util.PasswordUtil;
import com.exam.util.InputValidator;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // Authenticate a user using email and password

public User login(String email, String password) throws SQLException {

    if (!InputValidator.isValidEmail(email)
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

    // Do not expose password hash to UI
    user.setPasswordHash(null);

    return user;
}

    // Update student profile

public boolean updateProfile(User user, String fullName,
                             String displayName) throws SQLException {

    if (user == null || !"STUDENT".equals(user.getRole())) {
        throw new SecurityException(
                "Only students can update their profiles."
        );
    }

    if (!InputValidator.isNotBlank(fullName)
            || !InputValidator.isNotBlank(displayName)) {
        throw new IllegalArgumentException(
                "Full name and display name are required."
        );
    }

    String updatedFullName = fullName.trim();
    String updatedDisplayName = displayName.trim();

    User updatedUser = new User();
    updatedUser.setUserId(user.getUserId());
    updatedUser.setFullName(updatedFullName);
    updatedUser.setDisplayName(updatedDisplayName);

    boolean updated = userDAO.updateProfile(updatedUser);

    if (updated) {
        user.setFullName(updatedFullName);
        user.setDisplayName(updatedDisplayName);
    }

    return updated;
}

public boolean registerStudent(String fullName,
                               String displayName,
                               String email,
                               String plainPassword) throws SQLException {

    // Validate required fields
    if (!InputValidator.isNotBlank(fullName)
            || !InputValidator.isNotBlank(displayName)) {
        throw new IllegalArgumentException(
                "Full name and display name are required."
        );
    }

    // Validate email
    if (!InputValidator.isValidEmail(email)) {
        throw new IllegalArgumentException(
                "Please enter a valid email address."
        );
    }

    // Validate password strength
    if (!InputValidator.isStrongPassword(plainPassword)) {
        throw new IllegalArgumentException(
                "Password must contain at least 8 characters, "
                + "uppercase, lowercase, number and special character."
        );
    }

    String normalizedEmail = email.trim().toLowerCase();

    // Prevent duplicate email registration
    if (userDAO.emailExists(normalizedEmail)) {
        throw new IllegalArgumentException(
                "An account with this email already exists."
        );
    }

    // Hash password before storing it
    String hashedPassword = PasswordUtil.hashPassword(plainPassword);

    // Public registration can only create STUDENT accounts
    User newUser = new User(
            fullName.trim(),
            displayName.trim(),
            normalizedEmail,
            hashedPassword,
            "STUDENT"
    );

    return userDAO.createUser(newUser);
}
}
