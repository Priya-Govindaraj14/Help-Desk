package com.helpdesk.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.helpdesk.dao.impl.StatusHistoryDAO;
import com.helpdesk.dao.impl.TicketDAO;
import com.helpdesk.database.DatabaseConnection;
import com.helpdesk.model.StatusHistory;
import com.helpdesk.model.Ticket;

/**
 * TicketService - Handles all ticket operations
 * CORRECTED: Proper error handling and status history tracking
 */
public class TicketService {

    private final TicketDAO ticketDAO;
    private final StatusHistoryDAO historyDAO;
    private final NotificationService notificationService;

    public TicketService() {
        TicketDAO tdao = null;
        StatusHistoryDAO sdao = null;
        NotificationService nService = null;
        
        try {
            Connection conn = DatabaseConnection.getStaticConnection();
            tdao = new TicketDAO(conn);
            sdao = new StatusHistoryDAO(conn);
            nService = new NotificationService();
        } catch (Exception e) {
            System.err.println("❌ Error initializing TicketService: " + e.getMessage());
            e.printStackTrace();
        }
        
        this.ticketDAO = tdao;
        this.historyDAO = sdao;
        this.notificationService = nService != null ? nService : new NotificationService();
    }

    // ==================== CREATE TICKET ====================

    /**
     * Create ticket with individual parameters
     */
    public int createTicket(int userId, String title, String description, String priority, String category) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return -1;
            }

            Ticket ticket = new Ticket();
            ticket.setUserId(userId);
            ticket.setTitle(title);
            ticket.setDescription(description);
            ticket.setPriority(priority != null ? priority : "MEDIUM");
            ticket.setCategory(category != null ? category : "General");
            ticket.setStatus("OPEN");
            ticket.setCreatedAt(LocalDateTime.now());

            ticketDAO.save(ticket);
            System.out.println("✓ Ticket created: #" + ticket.getTicketId());

            // Notify ticket creation (safely)
            if (notificationService != null) {
                try {
                    notificationService.notifyTicketCreated(userId, ticket.getTicketId());
                } catch (Exception e) {
                    System.err.println("⚠️ Notification error (won't fail ticket creation): " + e.getMessage());
                }
            }

            return ticket.getTicketId();
        } catch (SQLException e) {
            System.err.println("❌ Error creating ticket: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Create ticket from object
     */
    public boolean createTicket(Ticket ticket) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return false;
            }

            if (ticket.getStatus() == null || ticket.getStatus().isEmpty()) {
                ticket.setStatus("OPEN");
            }
            if (ticket.getCreatedAt() == null) {
                ticket.setCreatedAt(LocalDateTime.now());
            }

            ticketDAO.save(ticket);
            System.out.println("✓ Ticket created: #" + ticket.getTicketId());

            // Notify ticket creation (safely)
            if (notificationService != null) {
                try {
                    notificationService.notifyTicketCreated(ticket.getUserId(), ticket.getTicketId());
                } catch (Exception e) {
                    System.err.println("⚠️ Notification error (won't fail ticket creation): " + e.getMessage());
                }
            }

            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error creating ticket: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==================== GET TICKET(S) ====================

    /**
     * Get ticket by ID
     */
    public Ticket getTicketById(int ticketId) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return null;
            }
            return ticketDAO.findById(ticketId);
        } catch (SQLException e) {
            System.err.println("❌ Error fetching ticket: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get all tickets
     */
    public List<Ticket> getAllTickets() {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new ArrayList<>();
            }
            return ticketDAO.findAll();
        } catch (SQLException e) {
            System.err.println("❌ Error fetching all tickets: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Get tickets by user
     */
    public List<Ticket> getTicketsByUser(int userId) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new ArrayList<>();
            }
            return ticketDAO.findByUserId(userId);
        } catch (SQLException e) {
            System.err.println("❌ Error fetching tickets by user: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Get tickets assigned to agent
     */
    public List<Ticket> getAgentTickets(int agentId) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new ArrayList<>();
            }
            return ticketDAO.findByAgentId(agentId);
        } catch (SQLException e) {
            System.err.println("❌ Error fetching agent tickets: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Get unassigned tickets
     */
    public List<Ticket> getUnassignedTickets() {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new ArrayList<>();
            }
            return ticketDAO.findUnassigned();
        } catch (SQLException e) {
            System.err.println("❌ Error fetching unassigned tickets: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Search tickets
     */
    public List<Ticket> searchTickets(String query) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new ArrayList<>();
            }
            return ticketDAO.search(query);
        } catch (SQLException e) {
            System.err.println("❌ Error searching tickets: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ==================== STATISTICS ====================

    /**
     * Ticket statistics class
     */
    public static class TicketStats {
        public final int totalTickets;
        public final int openTickets;
        public final int inProgressTickets;
        public final int resolvedTickets;
        public final int closedTickets;

        public TicketStats(int total, int open, int inProgress, int resolved, int closed) {
            this.totalTickets = total;
            this.openTickets = open;
            this.inProgressTickets = inProgress;
            this.resolvedTickets = resolved;
            this.closedTickets = closed;
        }
    }

    /**
     * Get ticket statistics
     */
    public TicketStats getTicketStats() {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new TicketStats(0, 0, 0, 0, 0);
            }

            List<Ticket> all = ticketDAO.findAll();
            int open = 0, inProgress = 0, resolved = 0, closed = 0;

            for (Ticket t : all) {
                String status = t.getStatus();
                if (status != null) {
                    switch (status.toUpperCase()) {
                        case "OPEN":
                            open++;
                            break;
                        case "IN_PROGRESS":
                            inProgress++;
                            break;
                        case "RESOLVED":
                            resolved++;
                            break;
                        case "CLOSED":
                            closed++;
                            break;
                    }
                }
            }

            return new TicketStats(all.size(), open, inProgress, resolved, closed);
        } catch (SQLException e) {
            System.err.println("❌ Error calculating ticket stats: " + e.getMessage());
            e.printStackTrace();
            return new TicketStats(0, 0, 0, 0, 0);
        }
    }

    // ==================== UPDATE STATUS ====================

    /**
     * Update ticket status with history tracking
     * FIXED: Properly saves status history and handles errors
     */
    public boolean updateTicketStatus(int ticketId, String newStatus, int changedBy, String comment) {
        try {
            if (ticketDAO == null || historyDAO == null) {
                System.err.println("❌ DAOs not initialized");
                return false;
            }

            Ticket ticket = ticketDAO.findById(ticketId);
            if (ticket == null) {
                System.err.println("❌ Ticket #" + ticketId + " not found");
                return false;
            }

            String oldStatus = ticket.getStatus();

            // Skip if status hasn't changed
            if (oldStatus != null && oldStatus.equals(newStatus)) {
                System.out.println("⚠️ Ticket already has status: " + newStatus);
                return true;
            }

            // Create status history entry BEFORE updating ticket
            try {
                StatusHistory history = new StatusHistory();
                history.setTicketId(ticketId);
                history.setOldStatus(oldStatus);
                history.setNewStatus(newStatus);
                history.setChangedBy(changedBy);
                history.setComment(comment != null ? comment : "Status updated");
                history.setChangedAt(LocalDateTime.now());

                historyDAO.save(history);
                System.out.println("✓ Status history saved: " + oldStatus + " → " + newStatus);
            } catch (SQLException e) {
                System.err.println("⚠️ Warning: Status history not saved, but continuing with status update: " + e.getMessage());
                // Don't fail the entire operation if history fails
            }

            // Update ticket status
            ticket.setStatus(newStatus);
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketDAO.update(ticket);
            System.out.println("✓ Ticket #" + ticketId + " status updated: " + oldStatus + " → " + newStatus);

            // Send notifications (safely)
            if (notificationService != null) {
                try {
                    notificationService.notifyStatusChanged(ticket.getUserId(), ticketId, newStatus);
                    
                    if (ticket.getAgentId() != null && ticket.getAgentId() != ticket.getUserId()) {
                        notificationService.notifyStatusChanged(ticket.getAgentId(), ticketId, newStatus);
                    }
                } catch (Exception e) {
                    System.err.println("⚠️ Notification error: " + e.getMessage());
                    // Don't fail if notification fails
                }
            }

            return true;

        } catch (SQLException e) {
            System.err.println("❌ Error updating ticket status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==================== ASSIGN ====================

    /**
     * Assign ticket to agent
     */
    public boolean assignTicket(int ticketId, int agentId, int assignedBy) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return false;
            }

            Ticket ticket = ticketDAO.findById(ticketId);
            if (ticket == null) {
                System.err.println("❌ Ticket #" + ticketId + " not found");
                return false;
            }

            ticket.setAgentId(agentId);
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketDAO.update(ticket);
            System.out.println("✓ Ticket #" + ticketId + " assigned to Agent #" + agentId);

            // Send notification (safely)
            if (notificationService != null) {
                try {
                    notificationService.notifyTicketAssigned(agentId, ticketId, ticket.getTitle());
                } catch (Exception e) {
                    System.err.println("⚠️ Notification error: " + e.getMessage());
                    // Don't fail if notification fails
                }
            }

            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error assigning ticket: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==================== RESOLVE / CLOSE ====================

    /**
     * Resolve ticket
     */
    public boolean resolveTicket(int ticketId, int resolvedBy, String resolution) {
        return updateTicketStatus(ticketId, "RESOLVED", resolvedBy, 
                "Resolved: " + (resolution != null ? resolution : ""));
    }

    /**
     * Close ticket
     */
    public boolean closeTicket(int ticketId, int closedBy) {
        return updateTicketStatus(ticketId, "CLOSED", closedBy, "Ticket closed");
    }

    // ==================== PRIORITY ====================

    /**
     * Update ticket priority
     */
    public boolean updateTicketPriority(int ticketId, String newPriority, int updatedBy) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return false;
            }

            Ticket ticket = ticketDAO.findById(ticketId);
            if (ticket == null) {
                System.err.println("❌ Ticket #" + ticketId + " not found");
                return false;
            }

            ticket.setPriority(newPriority);
            ticket.setUpdatedAt(LocalDateTime.now());
            ticketDAO.update(ticket);
            System.out.println("✓ Ticket #" + ticketId + " priority updated to: " + newPriority);
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error updating priority: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==================== DELETE ====================

    /**
     * Delete ticket
     */
    public boolean deleteTicket(int ticketId) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return false;
            }

            ticketDAO.delete(ticketId);
            System.out.println("✓ Ticket #" + ticketId + " deleted");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error deleting ticket: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==================== FIND BY STATUS/PRIORITY ====================

    /**
     * Get tickets by status
     */
    public List<Ticket> getTicketsByStatus(String status) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new ArrayList<>();
            }
            return ticketDAO.findByStatus(status);
        } catch (SQLException e) {
            System.err.println("❌ Error fetching tickets by status: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Get tickets by priority
     */
    public List<Ticket> getTicketsByPriority(String priority) {
        try {
            if (ticketDAO == null) {
                System.err.println("❌ TicketDAO not initialized");
                return new ArrayList<>();
            }
            return ticketDAO.findByPriority(priority);
        } catch (SQLException e) {
            System.err.println("❌ Error fetching tickets by priority: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}