package com.helpdesk.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.helpdesk.dao.impl.NotificationDAO;
import com.helpdesk.database.DatabaseConnection;
import com.helpdesk.model.Notification;

/**
 * NotificationService - thin wrapper around NotificationDAO exposing safe, friendly methods
 * used by UI components (NotificationCenter) and other services.
 * FIXED: Made createNotification() PUBLIC so other services can use it
 */
public class NotificationService {

    private final NotificationDAO notificationDAO;

    public NotificationService() {
        NotificationDAO tmp = null;
        try {
            tmp = new NotificationDAO(DatabaseConnection.getStaticConnection());
        } catch (Exception e) {
            // If static connection fails, log and keep tmp null; methods check for null.
            System.err.println("⚠️ NotificationService initialization warning: " + e.getMessage());
        }
        this.notificationDAO = tmp;
    }

    // ==================== READ ====================

    /**
     * Get user notifications (default limit 100)
     */
    public List<Notification> getUserNotifications(int userId) {
        return getUserNotifications(userId, 100);
    }

    /**
     * Get user notifications with limit
     */
    public List<Notification> getUserNotifications(int userId, int limit) {
        if (notificationDAO == null) return new ArrayList<>();
        try {
            return notificationDAO.findByUserId(userId, limit);
        } catch (SQLException e) {
            System.err.println("❌ Error fetching user notifications: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get unread notifications for user
     */
    public List<Notification> getUnreadNotifications(int userId) {
        if (notificationDAO == null) return new ArrayList<>();
        try {
            return notificationDAO.findUnreadByUserId(userId);
        } catch (SQLException e) {
            System.err.println("❌ Error fetching unread notifications: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get unread count for user
     */
    public int getUnreadCount(int userId) {
        if (notificationDAO == null) return 0;
        try {
            return notificationDAO.getUnreadCount(userId);
        } catch (SQLException e) {
            System.err.println("❌ Error getting unread count: " + e.getMessage());
            return 0;
        }
    }

    // ==================== MARK READ ====================

    /**
     * Mark single notification as read
     */
    public boolean markAsRead(int notificationId) {
        if (notificationDAO == null) return false;
        try {
            return notificationDAO.markAsRead(notificationId);
        } catch (SQLException e) {
            System.err.println("❌ Error marking notification as read: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mark all notifications as read for user
     */
    public boolean markAllAsRead(int userId) {
        if (notificationDAO == null) return false;
        try {
            return notificationDAO.markAllAsRead(userId);
        } catch (SQLException e) {
            System.err.println("❌ Error marking all as read: " + e.getMessage());
            return false;
        }
    }

    // ==================== CREATE - PUBLIC METHODS ====================

    /**
     * Create a notification - MAIN METHOD (PUBLIC)
     * FIXED: Made PUBLIC so other services can call it
     * 
     * @param userId User to notify
     * @param ticketId Associated ticket (can be null)
     * @param title Notification title
     * @param message Notification message
     * @param type Notification type (INFO, SUCCESS, WARNING, etc)
     * @return true if saved successfully
     */
    public boolean createNotification(int userId, Integer ticketId, String title, String message, String type) {
        if (notificationDAO == null) {
            System.err.println("❌ NotificationDAO not initialized");
            return false;
        }
        try {
            Notification n = new Notification();
            n.setUserId(userId);
            n.setTicketId(ticketId);
            n.setTitle(title);
            n.setMessage(message);
            n.setType(type != null ? type : "INFO");
            n.setRead(false);
            n.setCreatedAt(LocalDateTime.now());

            boolean saved = notificationDAO.save(n);
            if (saved) {
                System.out.println("✓ Notification created: " + type + " for User #" + userId);
            }
            return saved;
        } catch (SQLException e) {
            System.err.println("⚠️ Error creating notification: " + e.getMessage());
            return false;
        }
    }

    /**
     * Create notification (backwards-compatible, old signature)
     * FIXED: Made PUBLIC
     */
    public boolean createNotification(int ticketId, int userId, String title, String message) {
        Integer t = ticketId > 0 ? Integer.valueOf(ticketId) : null;
        return createNotification(userId, t, title, message, "INFO");
    }

    /**
     * Create and return the saved Notification object
     * FIXED: Made PUBLIC
     */
    public Notification createNotificationObject(int userId, Integer ticketId, String title, String message, String type) {
        if (notificationDAO == null) {
            System.err.println("❌ NotificationDAO not initialized");
            return null;
        }
        try {
            Notification n = new Notification();
            n.setUserId(userId);
            n.setTicketId(ticketId);
            n.setTitle(title);
            n.setMessage(message);
            n.setType(type != null ? type : "INFO");
            n.setRead(false);
            n.setCreatedAt(LocalDateTime.now());

            return notificationDAO.saveAndReturn(n);
        } catch (SQLException e) {
            System.err.println("⚠️ Error creating notification: " + e.getMessage());
            return null;
        }
    }

    // ==================== HELPER NOTIFICATIONS - PUBLIC ====================

    /**
     * Notify when ticket is created
     */
    public void notifyTicketCreated(int userId, int ticketId) {
        createNotification(userId, Integer.valueOf(ticketId), "Ticket Created",
                "Your ticket #" + ticketId + " has been created", "SUCCESS");
    }

    /**
     * Notify when ticket is assigned to agent
     */
    public void notifyTicketAssigned(int agentId, int ticketId, String ticketTitle) {
        createNotification(agentId, Integer.valueOf(ticketId), "Ticket Assigned",
                "New ticket assigned: " + ticketTitle, "INFO");
    }

    /**
     * Notify when ticket status changes
     */
    public void notifyStatusChanged(int userId, int ticketId, String newStatus) {
        String emoji = getStatusEmoji(newStatus);
        createNotification(userId, Integer.valueOf(ticketId), "Status Changed",
                emoji + " Ticket status changed to " + newStatus, "INFO");
    }

    /**
     * Notify when ticket is resolved
     */
    public void notifyTicketResolved(int userId, int ticketId) {
        createNotification(userId, Integer.valueOf(ticketId), "Ticket Resolved",
                "Your ticket #" + ticketId + " has been resolved", "SUCCESS");
    }

    /**
     * Notify for urgent ticket
     */
    public void notifyUrgentTicket(int agentId, int ticketId, String title) {
        createNotification(agentId, Integer.valueOf(ticketId), "URGENT Ticket",
                "High priority ticket #" + ticketId + " - " + title, "WARNING");
    }

    /**
     * Notify when ticket comment is added
     */
    public void notifyTicketComment(int userId, int ticketId, String commenterName) {
        createNotification(userId, Integer.valueOf(ticketId), "New Comment",
                commenterName + " commented on ticket #" + ticketId, "INFO");
    }

    /**
     * Notify when ticket is closed
     */
    public void notifyTicketClosed(int userId, int ticketId) {
        createNotification(userId, Integer.valueOf(ticketId), "Ticket Closed",
                "Your ticket #" + ticketId + " has been closed", "INFO");
    }

    /**
     * Notify ticket escalation
     */
    public void notifyTicketEscalated(int userId, int ticketId, String newPriority) {
        createNotification(userId, Integer.valueOf(ticketId), "Ticket Escalated",
                "Ticket #" + ticketId + " escalated to " + newPriority, "WARNING");
    }

    // ==================== UTILITY ====================

    /**
     * Get status emoji
     */
    private String getStatusEmoji(String status) {
        if (status == null) return "📢";
        return switch (status.toUpperCase()) {
            case "OPEN" -> "🔴";
            case "IN_PROGRESS" -> "🟡";
            case "RESOLVED" -> "✅";
            case "CLOSED" -> "⚫";
            default -> "📢";
        };
    }

    /**
     * Get all notifications (admin use)
     */
    public List<Notification> getAllNotifications() {
        if (notificationDAO == null) return new ArrayList<>();
        try {
            return notificationDAO.findAll();
        } catch (SQLException e) {
            System.err.println("❌ Error fetching all notifications: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}