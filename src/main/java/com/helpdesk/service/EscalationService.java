package com.helpdesk.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;

/**
 * EscalationService - FIXED
 * Properly calls NotificationService.createNotification() with correct parameters
 */
public class EscalationService {
    
    private TicketService ticketService;
    private NotificationService notificationService;
    private UserService userService;

    // Escalation thresholds (in hours)
    private static final int LOW_PRIORITY_THRESHOLD = 72;
    private static final int MEDIUM_PRIORITY_THRESHOLD = 48;
    private static final int HIGH_PRIORITY_THRESHOLD = 24;
    private static final int URGENT_PRIORITY_THRESHOLD = 12;

    public EscalationService() {
        this.ticketService = new TicketService();
        this.notificationService = new NotificationService();
        this.userService = new UserService();
    }

    /**
     * Check and escalate overdue tickets
     */
    public List<Ticket> checkAndEscalateTickets() throws SQLException {
        List<Ticket> escalatedTickets = new ArrayList<>();
        List<Ticket> allTickets = ticketService.getAllTickets();

        for (Ticket ticket : allTickets) {
            if (shouldEscalate(ticket)) {
                escalateTicket(ticket);
                escalatedTickets.add(ticket);
            }
        }

        return escalatedTickets;
    }

    /**
     * Check if ticket should be escalated
     */
    private boolean shouldEscalate(Ticket ticket) {
        if (ticket.getStatus().equals("CLOSED") || ticket.getStatus().equals("RESOLVED")) {
            return false;
        }

        long hoursOpen = ChronoUnit.HOURS.between(ticket.getCreatedAt(), LocalDateTime.now());
        
        switch (ticket.getPriority()) {
            case "LOW":
                return hoursOpen >= LOW_PRIORITY_THRESHOLD;
            case "MEDIUM":
                return hoursOpen >= MEDIUM_PRIORITY_THRESHOLD;
            case "HIGH":
                return hoursOpen >= HIGH_PRIORITY_THRESHOLD;
            case "URGENT":
                return hoursOpen >= URGENT_PRIORITY_THRESHOLD;
            default:
                return false;
        }
    }

    /**
     * Escalate ticket priority
     * FIXED: Proper method signature with (userId, ticketId, title, message, type)
     */
    private void escalateTicket(Ticket ticket) throws SQLException {
        String newPriority = getEscalatedPriority(ticket.getPriority());
        ticketService.updateTicketPriority(ticket.getTicketId(), newPriority, 0);

        // Notify all admins
        List<User> admins = userService.getUsersByRole("ADMIN");
        for (User admin : admins) {
            notificationService.createNotification(
                admin.getUserId(),                                          // userId (int)
                Integer.valueOf(ticket.getTicketId()),                      // ticketId (Integer)
                "Ticket #" + ticket.getTicketId() + " Escalated",           // title (String)
                "Priority escalated to " + newPriority,                     // message (String)
                "WARNING"                                                   // type (String)
            );
        }

        // Notify assigned agent if exists
        if (ticket.getAgentId() != null) {
            notificationService.createNotification(
                ticket.getAgentId(),                                        // userId (int)
                Integer.valueOf(ticket.getTicketId()),                      // ticketId (Integer)
                "Ticket #" + ticket.getTicketId() + " Escalated",           // title (String)
                "Priority escalated to " + newPriority,                     // message (String)
                "WARNING"                                                   // type (String)
            );
        }
    }

    /**
     * Get escalated priority level
     */
    private String getEscalatedPriority(String currentPriority) {
        switch (currentPriority) {
            case "LOW":
                return "MEDIUM";
            case "MEDIUM":
                return "HIGH";
            case "HIGH":
            case "URGENT":
                return "URGENT";
            default:
                return currentPriority;
        }
    }

    /**
     * Get overdue tickets
     */
    public List<Ticket> getOverdueTickets() throws SQLException {
        List<Ticket> overdueTickets = new ArrayList<>();
        List<Ticket> allTickets = ticketService.getAllTickets();

        for (Ticket ticket : allTickets) {
            if (shouldEscalate(ticket)) {
                overdueTickets.add(ticket);
            }
        }

        return overdueTickets;
    }

    /**
     * Get tickets nearing escalation
     */
    public List<Ticket> getTicketsNearingEscalation() throws SQLException {
        List<Ticket> nearingTickets = new ArrayList<>();
        List<Ticket> allTickets = ticketService.getAllTickets();

        for (Ticket ticket : allTickets) {
            if (ticket.getStatus().equals("CLOSED") || ticket.getStatus().equals("RESOLVED")) {
                continue;
            }

            long hoursOpen = ChronoUnit.HOURS.between(ticket.getCreatedAt(), LocalDateTime.now());
            int threshold = getThresholdForPriority(ticket.getPriority());
            
            // Check if ticket is within 25% of escalation threshold
            if (hoursOpen >= threshold * 0.75 && hoursOpen < threshold) {
                nearingTickets.add(ticket);
            }
        }

        return nearingTickets;
    }

    /**
     * Get threshold for priority
     */
    private int getThresholdForPriority(String priority) {
        switch (priority) {
            case "LOW":
                return LOW_PRIORITY_THRESHOLD;
            case "MEDIUM":
                return MEDIUM_PRIORITY_THRESHOLD;
            case "HIGH":
                return HIGH_PRIORITY_THRESHOLD;
            case "URGENT":
                return URGENT_PRIORITY_THRESHOLD;
            default:
                return MEDIUM_PRIORITY_THRESHOLD;
        }
    }

    /**
     * Manual escalation
     */
    public void manuallyEscalateTicket(int ticketId, String reason) throws SQLException {
        Ticket ticket = ticketService.getTicketById(ticketId);
        if (ticket != null) {
            escalateTicket(ticket);
            
            // Add comment about manual escalation
            ticketService.updateTicketStatus(
                ticketId,
                ticket.getStatus(),
                0,
                "Manually escalated: " + reason
            );
        }
    }
}