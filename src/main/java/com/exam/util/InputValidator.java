
package com.exam.util;

public class InputValidator {

    // Check whether a field is empty
    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Validate email format
    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        String emailRegex =
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        return email.trim().matches(emailRegex);
    }

    // Check password strength
    public static boolean isStrongPassword(String password) {

        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*[0-9].*");
        boolean hasSpecialCharacter =
                password.matches(".*[^A-Za-z0-9].*");

        return hasUppercase
                && hasLowercase
                && hasDigit
                && hasSpecialCharacter;
    }
}
