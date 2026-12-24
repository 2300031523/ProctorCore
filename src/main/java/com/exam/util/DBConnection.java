
package com.exam.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DBConnection {

    private static final String CONFIG_FILE = "/db.properties";

    public static Connection getConnection() throws SQLException {

        Properties properties = new Properties();

        try (InputStream input = DBConnection.class
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new SQLException(
                    "db.properties file not found in resources folder"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new SQLException(
                "Unable to load database configuration", e
            );
        }

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        if (url == null || url.isBlank()
                || username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new SQLException(
                "Database configuration is incomplete"
            );
        }

        return DriverManager.getConnection(
            url, username, password
        );
    }
}
