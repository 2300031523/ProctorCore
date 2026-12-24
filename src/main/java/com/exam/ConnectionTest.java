
package com.exam;

import java.sql.Connection;
import com.exam.util.DBConnection;

public class ConnectionTest {

    public static void main(String[] args) {

        try (Connection connection =
                DBConnection.getConnection()) {

            if (connection != null &&
                    !connection.isClosed()) {

                System.out.println(
                    "MySQL Database Connected Successfully!"
                );

                System.out.println(
                    "Database: " +
                    connection.getCatalog()
                );
            }

        } catch (Exception e) {

            System.out.println(
                "Database Connection Failed!"
            );

            e.printStackTrace();
        }
    }
}
