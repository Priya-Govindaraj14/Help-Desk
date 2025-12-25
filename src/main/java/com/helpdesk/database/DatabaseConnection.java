package com.helpdesk.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:helpdesk.db";
    private static Connection staticConnection = null;
    
    // Instance method - for use with new DatabaseConnection().getConnection()
    public Connection getConnection() throws SQLException {
        return createConnection();
    }
    
    // Static method - for use with DatabaseConnection.getStaticConnection()
    public static Connection getStaticConnection() throws SQLException {
        if (staticConnection == null || staticConnection.isClosed()) {
            staticConnection = createConnection();
        }
        return staticConnection;
    }
    
    // Creates a new connection with auto-commit enabled
    private static Connection createConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(URL);
            
            // IMPORTANT: Enable auto-commit so changes are immediately visible
            conn.setAutoCommit(true);
            
            return conn;
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found", e);
        }
    }
    
    public static void closeConnection() {
        if (staticConnection != null) {
            try {
                staticConnection.close();
                staticConnection = null;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}