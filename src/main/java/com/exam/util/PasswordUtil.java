
package com.exam.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Convert plain password into a secure BCrypt hash
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    // Verify entered password against the stored hash
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
