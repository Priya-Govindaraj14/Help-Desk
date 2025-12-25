package com.helpdesk.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.helpdesk.util.PasswordUtil;

/**
 * Tool to repair database and fix password hashing for existing users
 * Run this ONCE if you're having login issues with existing users
 */
public class DatabaseRepairTool {
    
    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  DATABASE REPAIR TOOL");
        System.out.println("  Fixing password hashing for existing users");
        System.out.println("==============================================");
        System.out.println();
        
        repairAllUsers();
    }
    
    /**
     * Repair all users by recreating their password hashes with proper salt
     */
    public static void repairAllUsers() {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getStaticConnection();
            
            // Check if users table exists and has data
            String checkSql = "SELECT COUNT(*) FROM users";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            ResultSet rs = checkStmt.executeQuery();
            
            int userCount = 0;
            if (rs.next()) {
                userCount = rs.getInt(1);
            }
            
            System.out.println("Found " + userCount + " users in database");
            System.out.println();
            
            if (userCount == 0) {
                System.out.println("No users found. Running database initialization...");
                DatabaseInitializer.initialize();
                System.out.println("✅ Database initialized with default users");
                return;
            }
            
            // Get all users
            String selectSql = "SELECT id, username, password, salt FROM users";
            PreparedStatement selectStmt = conn.prepareStatement(selectSql);
            rs = selectStmt.executeQuery();
            
            int repairedCount = 0;
            
            while (rs.next()) {
                int userId = rs.getInt("id");
                String username = rs.getString("username");
                String currentSalt = rs.getString("salt");
                
                System.out.println("Processing user: " + username);
                
                // Check if this user needs repair
                if (currentSalt == null || currentSalt.isEmpty() || currentSalt.equals("null")) {
                    System.out.println("  ⚠️  User has no salt - needs repair");
                    
                    // For default users, we know their original passwords
                    String originalPassword = getDefaultPassword(username);
                    
                    if (originalPassword != null) {
                        repairUser(conn, userId, username, originalPassword);
                        repairedCount++;
                        System.out.println("  ✅ Repaired: " + username + " (password: " + originalPassword + ")");
                    } else {
                        System.out.println("  ⚠️  Unknown original password - skipping");
                        System.out.println("     You'll need to manually reset this user's password");
                    }
                } else {
                    System.out.println("  ✓ User already has proper salt - no repair needed");
                }
                
                System.out.println();
            }
            
            System.out.println("==============================================");
            System.out.println("Repair complete!");
            System.out.println("Users repaired: " + repairedCount + " / " + userCount);
            System.out.println("==============================================");
            
        } catch (SQLException e) {
            System.err.println("❌ Repair failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Repair a single user's password hash
     */
    private static void repairUser(Connection conn, int userId, String username, String originalPassword) 
            throws SQLException {
        
        // Generate new salt
        String newSalt = PasswordUtil.generateSalt();
        
        // Hash password with new salt
        String newHashedPassword = PasswordUtil.hash(originalPassword, newSalt);
        
        // Update database
        String updateSql = "UPDATE users SET password = ?, salt = ? WHERE id = ?";
        PreparedStatement updateStmt = conn.prepareStatement(updateSql);
        updateStmt.setString(1, newHashedPassword);
        updateStmt.setString(2, newSalt);
        updateStmt.setInt(3, userId);
        updateStmt.executeUpdate();
    }
    
    /**
     * Get default password for known users
     */
    private static String getDefaultPassword(String username) {
        switch (username.toLowerCase()) {
            case "admin":
                return "admin123";
            case "agent":
                return "agent123";
            case "user":
                return "user123";
            case "priya123":
                // If you know the password for Priya123, add it here
                return null; // Change this to the actual password
            default:
                return null;
        }
    }
    
    /**
     * Create a new user with proper password hashing
     */
    public static void createUser(String username, String password, String email, 
                                  String fullName, String role) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getStaticConnection();
            
            // Check if user already exists
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("❌ User already exists: " + username);
                return;
            }
            
            // Generate salt and hash password
            String salt = PasswordUtil.generateSalt();
            String hashedPassword = PasswordUtil.hash(password, salt);
            
            // Insert user
            String insertSql = "INSERT INTO users (username, password, salt, email, full_name, role, created_at) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setString(1, username);
            insertStmt.setString(2, hashedPassword);
            insertStmt.setString(3, salt);
            insertStmt.setString(4, email);
            insertStmt.setString(5, fullName);
            insertStmt.setString(6, role);
            insertStmt.setLong(7, System.currentTimeMillis());
            
            insertStmt.executeUpdate();
            
            System.out.println("✅ User created successfully: " + username);
            System.out.println("   Password: " + password);
            System.out.println("   Role: " + role);
            
        } catch (SQLException e) {
            System.err.println("❌ Failed to create user: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Delete all users and recreate default ones
     */
    public static void resetDatabase() {
        System.out.println("⚠️  RESETTING DATABASE - All users will be deleted!");
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getStaticConnection();
            
            // Delete all users
            String deleteSql = "DELETE FROM users";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
            int deleted = deleteStmt.executeUpdate();
            
            System.out.println("Deleted " + deleted + " users");
            
            // Recreate default users
            DatabaseInitializer.initialize();
            
            System.out.println("✅ Database reset complete!");
            System.out.println();
            System.out.println("Default accounts recreated:");
            System.out.println("  - admin / admin123");
            System.out.println("  - agent / agent123");
            System.out.println("  - user / user123");
            
        } catch (SQLException e) {
            System.err.println("❌ Reset failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}