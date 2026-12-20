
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
}
