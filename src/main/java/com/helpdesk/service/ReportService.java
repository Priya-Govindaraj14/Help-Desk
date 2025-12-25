package com.helpdesk.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.helpdesk.model.Priority;
import com.helpdesk.model.Status;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;

public class ReportService {
    private final TicketService ticketService;
    private final UserService userService;
    private final AgentService agentService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ReportService() {
        this.ticketService = new TicketService();
        this.userService = new UserService();
        this.agentService = new AgentService();
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(FORMATTER);
    }

    public String generateTicketSummaryReport() {
        TicketService.TicketStats stats = ticketService.getTicketStats();

        StringBuilder report = new StringBuilder();
        report.append("=== TICKET SUMMARY REPORT ===\n");
        report.append("Generated: ").append(formatDateTime(LocalDateTime.now())).append("\n\n");

        report.append("Total Tickets: ").append(stats.totalTickets).append("\n");
        report.append("Open: ").append(stats.openTickets).append("\n");
        report.append("In Progress: ").append(stats.inProgressTickets).append("\n");
        report.append("Resolved: ").append(stats.resolvedTickets).append("\n");
        report.append("Closed: ").append(stats.closedTickets).append("\n");

        if (stats.totalTickets > 0) {
            double resolvedPercent = (stats.resolvedTickets * 100.0) / stats.totalTickets;
            double activePercent = ((stats.openTickets + stats.inProgressTickets) * 100.0) / stats.totalTickets;

            report.append("\nResolution Rate: ").append(String.format("%.1f%%", resolvedPercent)).append("\n");
            report.append("Active Tickets: ").append(String.format("%.1f%%", activePercent)).append("\n");
        }

        return report.toString();
    }

    public String generatePriorityReport() {
        List<Ticket> allTickets = ticketService.getAllTickets();

        Map<Priority, Integer> distribution = new HashMap<>();
        for (Priority p : Priority.values()) {
            distribution.put(p, 0);
        }

        for (Ticket ticket : allTickets) {
            Status status = Status.fromString(ticket.getStatus());
            if (status != null && status != Status.CLOSED) {
                Priority priority = Priority.fromString(ticket.getPriority());
                if (priority != null) {
                    distribution.merge(priority, 1, Integer::sum);
                }
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("=== PRIORITY DISTRIBUTION REPORT ===\n");
        report.append("Generated: ").append(formatDateTime(LocalDateTime.now())).append("\n\n");
        report.append("Active Tickets by Priority:\n");

        for (Priority priority : Priority.values()) {
            int count = distribution.get(priority);
            report.append(String.format("  %s: %d\n", priority.getDisplayName(), count));
        }

        return report.toString();
    }

    public String generateUserActivityReport() {
        UserService.UserStats stats = userService.getUserStats();

        StringBuilder report = new StringBuilder();
        report.append("=== USER ACTIVITY REPORT ===\n");
        report.append("Generated: ").append(formatDateTime(LocalDateTime.now())).append("\n\n");

        report.append("Total Users: ").append(stats.totalUsers).append("\n");
        report.append("Administrators: ").append(stats.adminCount).append("\n");
        report.append("Agents: ").append(stats.agentCount).append("\n");

        int regularUsers = stats.totalUsers - stats.adminCount - stats.agentCount;
        report.append("Regular Users: ").append(regularUsers).append("\n");

        return report.toString();
    }

    public String generateAgentPerformanceReport() {
        Map<User, AgentService.AgentWorkload> workloads = agentService.getAllAgentWorkloads();

        StringBuilder report = new StringBuilder();
        report.append("=== AGENT PERFORMANCE REPORT ===\n");
        report.append("Generated: ").append(formatDateTime(LocalDateTime.now())).append("\n\n");

        if (workloads.isEmpty()) {
            report.append("No agents found.\n");
        } else {
            for (Map.Entry<User, AgentService.AgentWorkload> entry : workloads.entrySet()) {
                User agent = entry.getKey();
                AgentService.AgentWorkload workload = entry.getValue();

                report.append("Agent: ").append(agent.getUsername()).append("\n");
                report.append("  Total Assigned: ").append(workload.assignedTickets).append("\n");
                report.append("  Open: ").append(workload.openTickets).append("\n");
                report.append("  In Progress: ").append(workload.inProgressTickets).append("\n");
                report.append("  Resolved: ").append(workload.resolvedTickets).append("\n");

                if (workload.assignedTickets > 0) {
                    double resolutionRate = (workload.resolvedTickets * 100.0) / workload.assignedTickets;
                    report.append("  Resolution Rate: ").append(String.format("%.1f%%", resolutionRate)).append("\n");
                }

                report.append("\n");
            }
        }

        return report.toString();
    }

    public String generateComprehensiveReport() {
        StringBuilder report = new StringBuilder();

        report.append("╔════════════════════════════════════════════╗\n");
        report.append("║    HELPDESK COMPREHENSIVE SYSTEM REPORT   ║\n");
        report.append("╚════════════════════════════════════════════╝\n\n");

        report.append(generateTicketSummaryReport()).append("\n\n");
        report.append(generatePriorityReport()).append("\n\n");
        report.append(generateUserActivityReport()).append("\n\n");
        report.append(generateAgentPerformanceReport()).append("\n");

        report.append("═══════════════════════════════════════════════\n");
        report.append("End of Report\n");

        return report.toString();
    }
}
