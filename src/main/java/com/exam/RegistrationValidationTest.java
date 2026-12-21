
package com.exam;

import com.exam.service.AuthService;

public class RegistrationValidationTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        // Test 1: Weak password
        try {
            authService.registerStudent(
                    "Test Student",
                    "Test",
                    "weaktest@example.com",
                    "student123"
            );

            System.out.println("FAIL: Weak password accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Weak password rejected.");
            System.out.println(e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Test 2: Invalid email
        try {
            authService.registerStudent(
                    "Test Student",
                    "Test",
                    "invalid-email",
                    "Student@123"
            );

            System.out.println("FAIL: Invalid email accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Invalid email rejected.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Test 3: Empty name
        try {
            authService.registerStudent(
                    " ",
                    "Test",
                    "emptytest@example.com",
                    "Student@123"
            );

            System.out.println("FAIL: Empty name accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Empty name rejected.");

        } catch (Exception e) {
            e.printStackTrace();
        }

     // Test 4: Successful student registration
     try {
         boolean result = authService.registerStudent(
                 "Demo Registration",
                 "Demo",
                 "demo.registration@example.com",
                 "Demo@12345"
         );

         if (result) {
             System.out.println("PASS: Student registered successfully.");
         } else {
             System.out.println("FAIL: Registration was unsuccessful.");
         }

     } catch (Exception e) {
         System.out.println("Registration test failed:");
         e.printStackTrace();
     }

    }
    
}
