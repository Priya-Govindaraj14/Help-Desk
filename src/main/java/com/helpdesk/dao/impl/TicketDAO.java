package com.helpdesk.dao.impl;

import java.sql.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import com.helpdesk.model.Ticket;

public class TicketDAO {

    private Connection connection;

    public TicketDAO(Connection connection) {
        this.connection = connection;

        try {
            if (!connection.getAutoCommit()) {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Ticket findById(int id) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTicket(rs);
                }
            }
        }
        return null;
    }

    public List<Ticket> findAll() throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets ORDER BY created_at DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tickets.add(mapResultSetToTicket(rs));
            }
        }

        return tickets;
    }

    public List<Ticket> findByUserId(int userId) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE user_id = ? ORDER BY created_at DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapResultSetToTicket(rs));
                }
            }
        }

        return tickets;
    }

    public List<Ticket> findByAgentId(int agentId) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE agent_id = ? ORDER BY created_at DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, agentId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapResultSetToTicket(rs));
                }
            }
        }

        return tickets;
    }

    public List<Ticket> findByStatus(String status) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE status = ? ORDER BY created_at DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapResultSetToTicket(rs));
                }
            }
        }

        return tickets;
    }

    public List<Ticket> findByPriority(String priority) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE priority = ? ORDER BY created_at DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, priority);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapResultSetToTicket(rs));
                }
            }
        }

        return tickets;
    }

    public void save(Ticket ticket) throws SQLException {

        String sql =
                "INSERT INTO tickets (title, description, priority, category, status, user_id, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, ticket.getTitle());
            stmt.setString(2, ticket.getDescription());
            stmt.setString(3, ticket.getPriority());
            stmt.setString(4, ticket.getCategory());
            stmt.setString(5, ticket.getStatus() != null ? ticket.getStatus() : "OPEN");
            stmt.setInt(6, ticket.getUserId());
            stmt.setTimestamp(7,
                Timestamp.valueOf(ticket.getCreatedAt() != null ? ticket.getCreatedAt() : LocalDateTime.now())
            );

            stmt.executeUpdate();

            if (!connection.getAutoCommit()) {
                connection.commit();
            }

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    ticket.setTicketId(rs.getInt(1));
                }
            }
        }
    }

    // ---------------- FIXED METHODS USING SAME CONNECTION ----------------

    public List<Ticket> findUnassigned() throws SQLException {
        String sql = "SELECT * FROM tickets WHERE agent_id IS NULL ORDER BY created_at DESC";

        List<Ticket> tickets = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                tickets.add(mapResultSetToTicket(rs));
            }
        }

        return tickets;
    }

    public List<Ticket> search(String query) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE " +
                "LOWER(title) LIKE ? OR " +
                "LOWER(description) LIKE ? OR " +
                "CAST(id AS TEXT) LIKE ? " +
                "ORDER BY created_at DESC";

        List<Ticket> tickets = new ArrayList<>();
        String pattern = "%" + query.toLowerCase() + "%";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapResultSetToTicket(rs));
                }
            }
        }

        return tickets;
    }

    // ---------------- FINAL SINGLE VERSION OF MAP METHOD ----------------

    private Ticket mapResultSetToTicket(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket();

        ticket.setTicketId(rs.getInt("id"));
        ticket.setTitle(rs.getString("title"));
        ticket.setDescription(rs.getString("description"));
        ticket.setPriority(rs.getString("priority"));
        ticket.setCategory(rs.getString("category"));
        ticket.setStatus(rs.getString("status"));
        ticket.setUserId(rs.getInt("user_id"));

        int agentId = rs.getInt("agent_id");
        if (!rs.wasNull()) {
            ticket.setAgentId(agentId);
        }

        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            ticket.setCreatedAt(parseDateTime(createdAt));
        }

        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) {
            ticket.setUpdatedAt(parseDateTime(updatedAt));
        }

        return ticket;
    }

    private LocalDateTime parseDateTime(String dateStr) {

        if (dateStr == null || dateStr.trim().isEmpty()) return null;

        try {
            try {
                long timestamp = Long.parseLong(dateStr);
                if (timestamp > 946684800000L && timestamp < 4102444800000L) {
                    return LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(timestamp),
                            ZoneId.systemDefault()
                    );
                }
            } catch (NumberFormatException ignored) {}

            try {
                return Timestamp.valueOf(dateStr).toLocalDateTime();
            } catch (Exception ignored) {}

            try {
                return LocalDateTime.parse(dateStr);
            } catch (Exception ignored) {}

            try {
                return LocalDateTime.parse(dateStr.replace(" ", "T"));
            } catch (Exception ignored) {}

            return LocalDateTime.now();

        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    public void update(Ticket ticket) throws SQLException {
        String sql = "UPDATE tickets SET title = ?, description = ?, priority = ?, category = ?, " +
                     "status = ?, agent_id = ?, updated_at = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, ticket.getTitle());
            stmt.setString(2, ticket.getDescription());
            stmt.setString(3, ticket.getPriority());
            stmt.setString(4, ticket.getCategory());
            stmt.setString(5, ticket.getStatus());

            if (ticket.getAgentId() != null) {
                stmt.setInt(6, ticket.getAgentId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }

            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(8, ticket.getTicketId());
            stmt.executeUpdate();

            if (!connection.getAutoCommit()) connection.commit();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tickets WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();

            if (!connection.getAutoCommit()) connection.commit();
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tickets WHERE status = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }

        return 0;
    }
}
