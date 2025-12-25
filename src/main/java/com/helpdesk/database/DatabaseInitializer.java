package com.helpdesk.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.helpdesk.model.Role;
import com.helpdesk.util.PasswordUtil;

/**
 * DatabaseInitializer - FIXED
 * Creates all database tables with correct schema including:
 * - users, tickets, status_history, notifications
 */
public class DatabaseInitializer {

    public static void initialize() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = new DatabaseConnection().getConnection();
            stmt = conn.createStatement();

            // ==================== USERS TABLE ====================
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    username TEXT UNIQUE NOT NULL," +
                "    password TEXT NOT NULL," +
                "    salt TEXT NOT NULL," +
                "    email TEXT UNIQUE NOT NULL," +
                "    full_name TEXT," +
                "    role TEXT NOT NULL," +
                "    created_at TEXT DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            System.out.println("✓ Users table created");

            // ==================== TICKETS TABLE ====================
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS tickets (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    title TEXT NOT NULL," +
                "    description TEXT NOT NULL," +
                "    priority TEXT NOT NULL," +
                "    category TEXT," +
                "    status TEXT NOT NULL," +
                "    user_id INTEGER NOT NULL," +
                "    agent_id INTEGER," +
                "    created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                "    updated_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                "    FOREIGN KEY (user_id) REFERENCES users(id)," +
                "    FOREIGN KEY (agent_id) REFERENCES users(id)" +
                ")"
            );
            System.out.println("✓ Tickets table created");

            // MIGRATION: Add category column if it doesn't exist
            addColumnIfNotExists(conn, "tickets", "category", "TEXT");

            // ==================== STATUS_HISTORY TABLE ====================
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS status_history (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    ticket_id INTEGER NOT NULL," +
                "    old_status TEXT," +
                "    status TEXT NOT NULL," +
                "    changed_by INTEGER NOT NULL," +
                "    comment TEXT," +
                "    changed_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                "    FOREIGN KEY (ticket_id) REFERENCES tickets(id)," +
                "    FOREIGN KEY (changed_by) REFERENCES users(id)" +
                ")"
            );
            System.out.println("✓ Status_history table created");

            // ==================== NOTIFICATIONS TABLE - FIXED ====================
            // FIXED: Now includes ticket_id, title columns
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS notifications (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    user_id INTEGER NOT NULL," +
                "    ticket_id INTEGER," +
                "    title TEXT," +
                "    message TEXT NOT NULL," +
                "    type TEXT DEFAULT 'INFO'," +
                "    is_read INTEGER DEFAULT 0," +
                "    created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                "    FOREIGN KEY (user_id) REFERENCES users(id)," +
                "    FOREIGN KEY (ticket_id) REFERENCES tickets(id)" +
                ")"
            );
            System.out.println("✓ Notifications table created");

            // MIGRATION: Add missing columns to notifications if they don't exist
            addColumnIfNotExists(conn, "notifications", "ticket_id", "INTEGER");
            addColumnIfNotExists(conn, "notifications", "title", "TEXT");
            addColumnIfNotExists(conn, "notifications", "type", "TEXT");

            System.out.println("✅ Database tables initialized successfully.");
            createDefaultUsers(conn);

        } catch (SQLException e) {
            System.err.println("❌ Database initialization error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Helper method to add column if it doesn't exist (SQLite migration)
     * FIXED: Properly checks if column exists before adding
     */
    private static void addColumnIfNotExists(Connection conn, String table, String column, String type) {
        try {
            // Check if column exists by trying to query it
            String checkSql = "PRAGMA table_info(" + table + ")";
            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery(checkSql)) {
                
                boolean columnExists = false;
                while (rs.next()) {
                    String columnName = rs.getString("name");
                    if (columnName.equalsIgnoreCase(column)) {
                        columnExists = true;
                        break;
                    }
                }
                
                if (!columnExists) {
                    try (Statement alterStmt = conn.createStatement()) {
                        alterStmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
                        System.out.println("✓ Added column '" + column + "' to table '" + table + "'");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("⚠️ Migration warning for table '" + table + "': " + e.getMessage());
        }
    }

    /**
     * Create default users for testing
     */
    private static void createDefaultUsers(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password, salt, email, full_name, role) VALUES (?, ?, ?, ?, ?, ?)";

        createUserIfNotExists(conn, checkSql, insertSql, "admin", "admin123", 
            "admin@helpdesk.com", "System Administrator", Role.ADMIN.name());
        
        createUserIfNotExists(conn, checkSql, insertSql, "agent", "agent123", 
            "agent@helpdesk.com", "Support Agent", Role.AGENT.name());
        
        createUserIfNotExists(conn, checkSql, insertSql, "user", "user123", 
            "user@helpdesk.com", "Regular User", Role.USER.name());
        
        System.out.println("✓ Default users initialized");
    }

    /**
     * Create a user if it doesn't already exist
     */
    private static void createUserIfNotExists(Connection conn, String checkSql, 
            String insertSql, String username, String password, String email, 
            String fullName, String role) throws SQLException {
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, username);
            try (var rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String salt = PasswordUtil.generateSalt();
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, username);
                        insertStmt.setString(2, PasswordUtil.hash(password, salt));
                        insertStmt.setString(3, salt);
                        insertStmt.setString(4, email);
                        insertStmt.setString(5, fullName);
                        insertStmt.setString(6, role);
                        insertStmt.executeUpdate();
                        System.out.println("  ✓ Default " + role.toLowerCase() + 
                            " user created: " + username + " / " + password);
                    }
                }
            }
        }
    }
}