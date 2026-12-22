
package com.exam;

import com.exam.dao.UserDAO;

public class SQLInjectionTest {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        String maliciousInput = "' OR '1'='1' -- ";

        try {
            // Test 1: Search using malicious email
            boolean userFound =
                    userDAO.findByEmail(maliciousInput) != null;

            if (!userFound) {
                System.out.println(
                    "PASS: SQL injection blocked in findByEmail()."
                );
            } else {
                System.out.println(
                    "FAIL: Unexpected user returned."
                );
            }

            // Test 2: Check malicious email
            boolean emailExists =
                    userDAO.emailExists(maliciousInput);

            if (!emailExists) {
                System.out.println(
                    "PASS: SQL injection blocked in emailExists()."
                );
            } else {
                System.out.println(
                    "FAIL: Unexpected email match."
                );
            }

        } catch (Exception e) {
            System.out.println("Test failed:");
            e.printStackTrace();
        }
    }
}
