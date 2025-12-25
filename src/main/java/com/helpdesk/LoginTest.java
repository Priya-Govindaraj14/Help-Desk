package com.helpdesk;
import com.helpdesk.database.DatabaseInitializer;
import com.helpdesk.database.DatabaseRepairTool;
import com.helpdesk.model.User;
import com.helpdesk.service.AuthenticationService;
import com.helpdesk.util.Constants;

/**
 * Test program to verify login functionality
 * Run this to test if your login is working properly
 */
public class LoginTest {
    
    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  HELPDESK LOGIN SYSTEM TEST");
        System.out.println("==============================================");
        System.out.println();
        
        // Step 1: Initialize database
        System.out.println("Step 1: Initializing database...");
        DatabaseInitializer.initialize();
        System.out.println();
        
        // Step 2: Repair existing users (if any)
        System.out.println("Step 2: Repairing user passwords...");
        DatabaseRepairTool.repairAllUsers();
        System.out.println();
        
        // Step 3: Create AuthenticationService
        System.out.println("Step 3: Creating authentication service...");
        AuthenticationService authService = new AuthenticationService();
        System.out.println("✅ Authentication service ready");
        System.out.println();
        
        // Step 4: Test default users
        System.out.println("Step 4: Testing login for default users...");
        System.out.println();
        
        testLogin(authService, "admin", "admin123", Constants.ROLE_ADMIN);
        testLogin(authService, "agent", "agent123", Constants.ROLE_AGENT);
        testLogin(authService, "user", "user123", Constants.ROLE_USER);
        
        // Step 5: Test wrong password
        System.out.println();
        System.out.println("Step 5: Testing with wrong password...");
        testLogin(authService, "admin", "wrongpassword", null);
        
        // Step 6: Test registration
        System.out.println();
        System.out.println("Step 6: Testing user registration...");
        testRegistration(authService);
        
        System.out.println();
        System.out.println("==============================================");
        System.out.println("  TEST COMPLETE!");
        System.out.println("==============================================");
        System.out.println();
        System.out.println("If all tests passed, your login system is working correctly!");
        System.out.println("You can now use the LoginFrame with these credentials:");
        System.out.println("  - Admin: admin / admin123");
        System.out.println("  - Agent: agent / agent123");
        System.out.println("  - User: user / user123");
    }
    
    private static void testLogin(AuthenticationService authService, 
                                  String username, 
                                  String password, 
                                  String expectedRole) {
        
        System.out.println("Testing login: " + username + " / " + password);
        
        User user = authService.login(username, password);
        
        if (user != null) {
            if (expectedRole != null && user.getRole().equals(expectedRole)) {
                System.out.println("✅ SUCCESS: Login successful");
                System.out.println("   Username: " + user.getUsername());
                System.out.println("   Role: " + user.getRole());
                System.out.println("   Email: " + user.getEmail());
            } else if (expectedRole != null) {
                System.out.println("⚠️  WARNING: Login successful but role mismatch");
                System.out.println("   Expected: " + expectedRole);
                System.out.println("   Got: " + user.getRole());
            } else {
                System.out.println("⚠️  UNEXPECTED: Login should have failed but succeeded");
            }
        } else {
            if (expectedRole == null) {
                System.out.println("✅ SUCCESS: Login correctly failed (as expected)");
            } else {
                System.out.println("❌ FAILED: Login failed (should have succeeded)");
                System.out.println("   Expected role: " + expectedRole);
            }
        }
        System.out.println();
    }
    
    private static void testRegistration(AuthenticationService authService) {
        String testUsername = "testuser" + System.currentTimeMillis();
        String testPassword = "testpass123";
        String testEmail = "test@example.com";
        
        System.out.println("Registering new user: " + testUsername);
        
        boolean registered = authService.register(
            testUsername, 
            testPassword, 
            testEmail, 
            "Test User", 
            Constants.ROLE_USER
        );
        
        if (registered) {
            System.out.println("✅ Registration successful");
            
            // Try to login with new user
            System.out.println("Attempting to login with new user...");
            User user = authService.login(testUsername, testPassword);
            
            if (user != null) {
                System.out.println("✅ Login successful with newly registered user");
                System.out.println("   Username: " + user.getUsername());
                System.out.println("   Email: " + user.getEmail());
            } else {
                System.out.println("❌ Failed to login with newly registered user");
            }
        } else {
            System.out.println("❌ Registration failed");
        }
    }
}