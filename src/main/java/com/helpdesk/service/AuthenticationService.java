package com.helpdesk.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.helpdesk.dao.impl.UserDAO;
import com.helpdesk.database.DatabaseConnection;
import com.helpdesk.model.User;
import com.helpdesk.util.PasswordUtil;

public class AuthenticationService {
    
    private UserDAO userDAO;
    
    public AuthenticationService() {
        try {
            Connection conn = new DatabaseConnection().getConnection();
            this.userDAO = new UserDAO(conn);
        } catch (SQLException e) {
            System.err.println("Failed to initialize AuthenticationService: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Authenticate user with username and password
     * CRITICAL FIX: Properly validates hashed passwords with salt
     */
    public User login(String username, String password) {
        System.out.println("🔐 Login attempt for username: " + username);
        
        try {
            // Step 1: Retrieve user from database
            User user = userDAO.findByUsername(username);
            
            if (user == null) {
                System.out.println("❌ Login failed: User not found - " + username);
                return null;
            }
            
            System.out.println("✓ User found: " + username);
            System.out.println("   - User ID: " + user.getUserId());
            System.out.println("   - Role: " + user.getRole());
            System.out.println("   - Email: " + user.getEmail());
            
            // Step 2: Get the stored salt and hashed password
            String storedSalt = user.getSalt();
            String storedHashedPassword = user.getPassword();
            
            if (storedSalt == null || storedSalt.isEmpty()) {
                System.err.println("❌ ERROR: Salt is missing for user: " + username);
                System.err.println("   This means the user was created without proper password hashing.");
                System.err.println("   Please recreate the user or run database initialization again.");
                return null;
            }
            
            // Step 3: Hash the entered password with the stored salt
            String enteredHashedPassword = PasswordUtil.hash(password, storedSalt);
            
            // Debug information (remove in production)
            System.out.println("🔍 Password Verification:");
            System.out.println("   - Stored Hash: " + storedHashedPassword.substring(0, Math.min(20, storedHashedPassword.length())) + "...");
            System.out.println("   - Entered Hash: " + enteredHashedPassword.substring(0, Math.min(20, enteredHashedPassword.length())) + "...");
            System.out.println("   - Salt: " + storedSalt.substring(0, Math.min(10, storedSalt.length())) + "...");
            
            // Step 4: Compare the hashed passwords
            if (enteredHashedPassword.equals(storedHashedPassword)) {
                System.out.println("✅ Login successful for user: " + username + " (Role: " + user.getRole() + ")");
                return user;
            } else {
                System.out.println("❌ Login failed: Invalid password for user - " + username);
                return null;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Login error: " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.err.println("❌ Unexpected login error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Register a new user with proper password hashing
     */
    public boolean register(String username, String password, String email, 
                           String fullName, String role) {
        System.out.println("📝 Registration attempt for username: " + username);
        
        try {
            // Validation
            if (username == null || username.trim().isEmpty()) {
                System.out.println("❌ Registration failed: Username is empty");
                return false;
            }
            
            if (password == null || password.length() < 6) {
                System.out.println("❌ Registration failed: Password too short");
                return false;
            }
            
            // Check if username already exists
            if (userDAO.findByUsername(username) != null) {
                System.out.println("❌ Registration failed: Username already exists - " + username);
                return false;
            }
            
            // Check if email already exists
            if (email != null && !email.isEmpty() && userDAO.findByEmail(email) != null) {
                System.out.println("❌ Registration failed: Email already exists - " + email);
                return false;
            }
            
            // Create new user with hashed password
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setFullName(fullName);
            user.setRole(role);
            
            // CRITICAL: Generate salt and hash password
            String salt = PasswordUtil.generateSalt();
            String hashedPassword = PasswordUtil.hash(password, salt);
            
            user.setSalt(salt);
            user.setPassword(hashedPassword);
            
            // Save to database
            userDAO.save(user);
            
            System.out.println("✅ Registration successful for user: " + username);
            System.out.println("   - Role: " + role);
            System.out.println("   - Email: " + email);
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Registration error: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("❌ Unexpected registration error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Validate if username exists (for registration)
     */
    public boolean isUsernameAvailable(String username) {
        try {
            return userDAO.findByUsername(username) == null;
        } catch (SQLException e) {
            System.err.println("Error checking username availability: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate if email exists (for registration)
     */
    public boolean isEmailAvailable(String email) {
        try {
            return userDAO.findByEmail(email) == null;
        } catch (SQLException e) {
            System.err.println("Error checking email availability: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Change user password
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                System.out.println("❌ Change password failed: User not found");
                return false;
            }
            
            // Verify old password
            String hashedOldPassword = PasswordUtil.hash(oldPassword, user.getSalt());
            if (!hashedOldPassword.equals(user.getPassword())) {
                System.out.println("❌ Change password failed: Invalid old password");
                return false;
            }
            
            // Generate new salt and hash new password
            String newSalt = PasswordUtil.generateSalt();
            String hashedNewPassword = PasswordUtil.hash(newPassword, newSalt);
            
            user.setSalt(newSalt);
            user.setPassword(hashedNewPassword);
            
            userDAO.update(user);
            
            System.out.println("✅ Password changed successfully for user: " + user.getUsername());
            return true;
            
        } catch (SQLException e) {
            System.err.println("❌ Change password error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
 public void logout() {
    // Clear session or login state
    System.out.println("Logged out");
}

    public User getUserById(int userId) {
        try {
            return userDAO.findById(userId);
        } catch (SQLException e) {
            System.err.println("Error retrieving user: " + e.getMessage());
            return null;
        }
    }
}