package com.helpdesk.service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.helpdesk.database.DatabaseConnection;
import com.helpdesk.model.User;

public class UserService {

    private Connection connection;

    public UserService() {
        try {
            this.connection = DatabaseConnection.getStaticConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize UserService", e);
        }
    }

    // ------------------------ CREATE USER --------------------------
    public boolean createUser(String username, String email, String fullName,
                              String password, String role) {

        String sql = "INSERT INTO users (username, email, full_name, password, role, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, NOW())";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, fullName);
            stmt.setString(4, password);
            stmt.setString(5, role.toUpperCase());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ------------------------ UPDATE USER --------------------------
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET email = ?, full_name = ?, role = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getFullName());
            stmt.setString(3, user.getRole().toUpperCase());
            stmt.setInt(4, user.getUserId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ------------------------ DELETE USER --------------------------
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ------------------------ GET USER BY ID --------------------------
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ------------------------ GET USER BY USERNAME --------------------------
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ------------------------ GET USERS BY ROLE --------------------------
    public List<User> getUsersByRole(String roleName) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, roleName.toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    // ------------------------ GET ALL USERS --------------------------
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    // ------------------------ USER STATS CLASS --------------------------
    public static class UserStats {
        public int totalUsers;
        public int adminCount;
        public int agentCount;
        public int userCount;
        public int activeUsers;
    }

    // ------------------------ GET USER STATS --------------------------
    public UserStats getUserStats() {
        UserStats stats = new UserStats();

        String sql = "SELECT " +
                "COUNT(*) AS total, " +
                "SUM(CASE WHEN role = 'ADMIN' THEN 1 ELSE 0 END) AS admins, " +
                "SUM(CASE WHEN role = 'AGENT' THEN 1 ELSE 0 END) AS agents, " +
                "SUM(CASE WHEN role = 'CUSTOMER' THEN 1 ELSE 0 END) AS customers " +
                "FROM users";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                stats.totalUsers = rs.getInt("total");
                stats.adminCount = rs.getInt("admins");
                stats.agentCount = rs.getInt("agents");
                stats.userCount = rs.getInt("customers");
                stats.activeUsers = stats.totalUsers;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }

    // ------------------------ UPDATE PASSWORD --------------------------
    public boolean updatePassword(int userId, String newHashedPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, newHashedPassword);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ------------------------ MAPPER --------------------------
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setPassword(rs.getString("password")); // Include password hash
        return user;
    }
}