
package com.exam;

import com.exam.util.InputValidator;

public class ValidationTest {

    public static void main(String[] args) {

        System.out.println("Email Tests:");

        System.out.println(
            InputValidator.isValidEmail("student@example.com")
        );

        System.out.println(
            InputValidator.isValidEmail("studentexample.com")
        );

        System.out.println("\nPassword Tests:");

        System.out.println(
            InputValidator.isStrongPassword("Student@123")
        );

        System.out.println(
            InputValidator.isStrongPassword("student123")
        );

        System.out.println("\nRequired Field Test:");

        System.out.println(
            InputValidator.isNotBlank("Nandhini")
        );

        System.out.println(
            InputValidator.isNotBlank(" ")
        );
    }
}
