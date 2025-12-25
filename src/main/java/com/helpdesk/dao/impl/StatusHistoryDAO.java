package com.helpdesk.dao.impl;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.helpdesk.model.StatusHistory;

/**
 * StatusHistoryDAO Implementation - FIXED
 * Database Schema: id, ticket_id, old_status, status, changed_by, comment, changed_at
 */
public class StatusHistoryDAO {
    
    private Connection connection;

    public StatusHistoryDAO(Connection connection) {
        this.connection = connection;
        ensureTableExists();
    }

    /**
     * Ensure status_history table exists with correct columns
     */
    private void ensureTableExists() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS status_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ticket_id INTEGER NOT NULL, " +
                "old_status TEXT, " +
                "status TEXT NOT NULL, " +           // Stores 'new_status' here
                "changed_by INTEGER NOT NULL, " +
                "comment TEXT, " +
                "changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(ticket_id) REFERENCES tickets(ticket_id), " +
                "FOREIGN KEY(changed_by) REFERENCES users(user_id))";

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(createTableSQL);
            System.out.println("✓ Table 'status_history' verified/created");
        } catch (SQLException e) {
            System.err.println("✗ Error creating status_history table: " + e.getMessage());
        }
    }

    /**
     * Save status history entry
     */
    public void save(StatusHistory history) throws SQLException {
        String sql = "INSERT INTO status_history (ticket_id, old_status, status, changed_by, comment, changed_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, history.getTicketId());
            stmt.setString(2, history.getOldStatus());
            stmt.setString(3, history.getNewStatus());                          // Maps to 'status' column
            stmt.setInt(4, history.getChangedBy());
            stmt.setString(5, history.getComment() != null ? history.getComment() : "");
            stmt.setTimestamp(6, Timestamp.valueOf(
                    history.getChangedAt() != null ? history.getChangedAt() : LocalDateTime.now()));
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    history.setId(rs.getInt(1));
                    System.out.println("✓ Status history saved: Ticket #" + history.getTicketId() + 
                            " (" + history.getOldStatus() + " → " + history.getNewStatus() + ")");
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Error saving status history: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Get all status history for a ticket
     */
    public List<StatusHistory> findByTicketId(int ticketId) throws SQLException {
        List<StatusHistory> historyList = new ArrayList<>();
        String sql = "SELECT id, ticket_id, old_status, status, changed_by, comment, changed_at " +
                     "FROM status_history WHERE ticket_id = ? ORDER BY changed_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    historyList.add(mapResultSetToHistory(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving status history: " + e.getMessage());
            throw e;
        }
        
        return historyList;
    }

    /**
     * Get all status history entries
     */
    public List<StatusHistory> findAll() throws SQLException {
        List<StatusHistory> historyList = new ArrayList<>();
        String sql = "SELECT id, ticket_id, old_status, status, changed_by, comment, changed_at " +
                     "FROM status_history ORDER BY changed_at DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                historyList.add(mapResultSetToHistory(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving all status history: " + e.getMessage());
            throw e;
        }
        
        return historyList;
    }

    /**
     * Get most recent status change for a ticket
     */
    public StatusHistory findMostRecent(int ticketId) throws SQLException {
        String sql = "SELECT id, ticket_id, old_status, status, changed_by, comment, changed_at " +
                     "FROM status_history WHERE ticket_id = ? ORDER BY changed_at DESC LIMIT 1";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToHistory(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving most recent status: " + e.getMessage());
            throw e;
        }
        
        return null;
    }

    /**
     * Map ResultSet to StatusHistory object
     */
    private StatusHistory mapResultSetToHistory(ResultSet rs) throws SQLException {
        StatusHistory history = new StatusHistory();
        history.setId(rs.getInt("id"));
        history.setTicketId(rs.getInt("ticket_id"));
        history.setOldStatus(rs.getString("old_status"));
        history.setNewStatus(rs.getString("status"));                           // From 'status' column
        history.setChangedBy(rs.getInt("changed_by"));
        history.setComment(rs.getString("comment"));
        
        Timestamp ts = rs.getTimestamp("changed_at");
        if (ts != null) {
            history.setChangedAt(ts.toLocalDateTime());
        }
        
        return history;
    }

    /**
     * Delete a status history entry
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM status_history WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.err.println("✗ Error deleting status history: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Delete all history for a ticket
     */
    public void deleteByTicketId(int ticketId) throws SQLException {
        String sql = "DELETE FROM status_history WHERE ticket_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("✗ Error deleting status history for ticket: " + e.getMessage());
            throw e;
        }
    }
}