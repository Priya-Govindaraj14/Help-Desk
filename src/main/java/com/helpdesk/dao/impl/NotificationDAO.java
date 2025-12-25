package com.helpdesk.dao.impl;

import com.helpdesk.model.Notification;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * NotificationDAO - fully featured DAO used by NotificationService.
 * Methods:
 *  - boolean save(Notification)
 *  - Notification saveAndReturn(Notification)
 *  - List<Notification> findByUserId(int)
 *  - List<Notification> findByUserId(int,int)
 *  - List<Notification> findUnreadByUserId(int)
 *  - boolean markAsRead(int)
 *  - boolean markAllAsRead(int)
 *  - int getUnreadCount(int)
 *  - List<Notification> findAll()
 */
public class NotificationDAO {
    private final Connection connection;

    public NotificationDAO(Connection connection) {
        this.connection = connection;
    }

    /** Insert notification and return true on success (sets id on model). */
    public boolean save(Notification notification) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, ticket_id, title, message, type, is_read, created_at) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, notification.getUserId());
            if (notification.getTicketId() != null) {
                stmt.setInt(2, notification.getTicketId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, notification.getTitle());
            stmt.setString(4, notification.getMessage());
            stmt.setString(5, notification.getType() != null ? notification.getType() : "INFO");
            stmt.setInt(6, notification.isRead() ? 1 : 0);

            LocalDateTime created = notification.getCreatedAt() != null ? notification.getCreatedAt() : LocalDateTime.now();
            stmt.setTimestamp(7, Timestamp.valueOf(created));

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        notification.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    /** Insert and return the saved notification (or null on failure). */
    public Notification saveAndReturn(Notification notification) throws SQLException {
        boolean ok = save(notification);
        return ok ? notification : null;
    }

    /** Default find (limit 100). */
    public List<Notification> findByUserId(int userId) throws SQLException {
        return findByUserId(userId, 100);
    }

    /** Find by user with limit. */
    public List<Notification> findByUserId(int userId, int limit) throws SQLException {
        List<Notification> out = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    out.add(mapRow(rs));
                }
            }
        }
        return out;
    }

    /** Find unread for a user. */
    public List<Notification> findUnreadByUserId(int userId) throws SQLException {
        List<Notification> out = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? AND is_read = 0 ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) out.add(mapRow(rs));
            }
        }
        return out;
    }

    /** Find all notifications (admin use). */
    public List<Notification> findAll() throws SQLException {
        List<Notification> out = new ArrayList<>();
        String sql = "SELECT * FROM notifications ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) out.add(mapRow(rs));
        }
        return out;
    }

    /** Mark single notification read; return true if updated a row. */
    public boolean markAsRead(int notificationId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, notificationId);
            return stmt.executeUpdate() > 0;
        }
    }

    /** Mark all user notifications as read; return true on success. */
    public boolean markAllAsRead(int userId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            return true;
        }
    }

    /** Get unread count for user. */
    public int getUnreadCount(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    /** Map DB row to model. */
    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        int t = rs.getInt("ticket_id");
        n.setTicketId(rs.wasNull() ? null : t);
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setType(rs.getString("type"));
        n.setRead(rs.getInt("is_read") == 1);
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            n.setCreatedAt(ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        return n;
    }
}
