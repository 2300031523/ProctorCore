
package com.exam;

import com.exam.model.User;
import com.exam.service.AuthService;

public class RoleRestrictionTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        User admin = new User();
        admin.setUserId(1);
        admin.setFullName("System Administrator");
        admin.setDisplayName("Admin");
        admin.setEmail("admin@example.com");
        admin.setRole("ADMIN");

        try {
            boolean result = authService.updateProfile(
                admin,
                "Updated Admin",
                "Updated"
            );

            System.out.println("Unexpected result: " + result);

        } catch (SecurityException e) {
            System.out.println("PASS: Admin profile update was blocked.");
            System.out.println(e.getMessage());

        } catch (Exception e) {
            System.out.println("Test failed:");
            e.printStackTrace();
        }
    }
}
	