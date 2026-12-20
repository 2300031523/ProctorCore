
package com.exam.dao;

import com.exam.model.User;
import com.exam.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // Find a user using their email address
    public User findByEmail(String email) throws SQLException {

        String sql = """
                SELECT user_id, full_name, display_name,
                       email, password_hash, role,
                       created_at, updated_at
                FROM users
                WHERE email = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    User user = new User();

                    user.setUserId(result.getLong("user_id"));
                    user.setFullName(result.getString("full_name"));
                    user.setDisplayName(result.getString("display_name"));
                    user.setEmail(result.getString("email"));
                    user.setPasswordHash(result.getString("password_hash"));
                    user.setRole(result.getString("role"));
                    user.setCreatedAt(result.getTimestamp("created_at"));
                    user.setUpdatedAt(result.getTimestamp("updated_at"));

                    return user;
                }
            }
        }

        return null;
    }

    // Check whether an email is already registered
    public boolean emailExists(String email) throws SQLException {

        String sql = "SELECT 1 FROM users WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // Insert a new user into the database
    public boolean createUser(User user) throws SQLException {

        String sql = """
                INSERT INTO users
                (full_name, display_name, email, password_hash, role)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getDisplayName());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPasswordHash());
            statement.setString(5, user.getRole());

            return statement.executeUpdate() == 1;
        }
    }

    // Update a user's profile information
    public boolean updateProfile(User user) throws SQLException {

        String sql = """
                UPDATE users
                SET full_name = ?, display_name = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getDisplayName());
            statement.setLong(3, user.getUserId());

            return statement.executeUpdate() == 1;
        }
    }

}
