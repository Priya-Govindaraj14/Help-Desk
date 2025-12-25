package com.helpdesk.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.helpdesk.model.Ticket;

public class TicketDAOTest {
    private Connection connection;

    public TicketDAOTest(Connection connection) {
        this.connection = connection;
    }

    public Ticket findById(int id) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE ticket_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToTicket(rs);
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
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tickets.add(mapResultSetToTicket(rs));
            }
        }
        return tickets;
    }

    public List<Ticket> findByAgentId(int agentId) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE agent_id = ? ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, agentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tickets.add(mapResultSetToTicket(rs));
            }
        }
        return tickets;
    }

    public List<Ticket> findByStatus(String status) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE status = ? ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tickets.add(mapResultSetToTicket(rs));
            }
        }
        return tickets;
    }

    public List<Ticket> findByPriority(String priority) throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE priority = ? ORDER BY created_at DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, priority);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tickets.add(mapResultSetToTicket(rs));
            }
        }
        return tickets;
    }

    public void save(Ticket ticket) throws SQLException {
        String sql = "INSERT INTO tickets (user_id, agent_id, title, description, status, priority, category, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, ticket.getUserId());
            if (ticket.getAgentId() != null) {
                stmt.setInt(2, ticket.getAgentId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, ticket.getTitle());
            stmt.setString(4, ticket.getDescription());
            stmt.setString(5, ticket.getStatus());
            stmt.setString(6, ticket.getPriority());
            stmt.setString(7, ticket.getCategory());
            stmt.setTimestamp(8, Timestamp.valueOf(ticket.getCreatedAt()));
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                ticket.setTicketId(rs.getInt(1));
            }
        }
    }

    public void update(Ticket ticket) throws SQLException {
        String sql = "UPDATE tickets SET user_id = ?, agent_id = ?, title = ?, description = ?, status = ?, priority = ?, category = ?, updated_at = ? WHERE ticket_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, ticket.getUserId());
            if (ticket.getAgentId() != null) {
                stmt.setInt(2, ticket.getAgentId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, ticket.getTitle());
            stmt.setString(4, ticket.getDescription());
            stmt.setString(5, ticket.getStatus());
            stmt.setString(6, ticket.getPriority());
            stmt.setString(7, ticket.getCategory());
            stmt.setTimestamp(8, Timestamp.valueOf(ticket.getUpdatedAt()));
            stmt.setInt(9, ticket.getTicketId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tickets WHERE ticket_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Ticket mapResultSetToTicket(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket();
        ticket.setTicketId(rs.getInt("ticket_id"));
        ticket.setUserId(rs.getInt("user_id"));
        
        int agentId = rs.getInt("agent_id");
        if (!rs.wasNull()) {
            ticket.setAgentId(agentId);
        }
        
        ticket.setTitle(rs.getString("title"));
        ticket.setDescription(rs.getString("description"));
        ticket.setStatus(rs.getString("status"));
        ticket.setPriority(rs.getString("priority"));
        ticket.setCategory(rs.getString("category"));
        ticket.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            ticket.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return ticket;
    }
}