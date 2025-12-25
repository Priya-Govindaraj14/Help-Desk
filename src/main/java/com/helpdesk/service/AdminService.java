package com.helpdesk.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.helpdesk.model.Priority;
import com.helpdesk.model.Status;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;

public class AdminService {

    private final UserService userService;
    private final TicketService ticketService;
    private final AgentService agentService;

    public AdminService() {
        this.userService = new UserService();
        this.ticketService = new TicketService();
        this.agentService = new AgentService();
    }

    // ------------------ SYSTEM DASHBOARD --------------------
    public SystemDashboard getSystemDashboard() {
        try {
            UserService.UserStats userStats = userService.getUserStats();
            TicketService.TicketStats ticketStats = ticketService.getTicketStats();

            List<Ticket> allTickets = ticketService.getAllTickets();

            Map<Priority, Integer> priorityDist = new HashMap<>();
            for (Priority p : Priority.values()) {
                priorityDist.put(p, 0);
            }

            for (Ticket ticket : allTickets) {
                Priority p = Priority.fromString(ticket.getPriority());
                if (p != null) {
                    priorityDist.merge(p, 1, Integer::sum);
                }
            }

            return new SystemDashboard(userStats, ticketStats, priorityDist);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ------------------ BASIC ADMIN ACTIONS --------------------
    public List<Ticket> getUnassignedTickets() {
        return ticketService.getUnassignedTickets();
    }

    public List<Ticket> getAllTickets() {
        return ticketService.getAllTickets();
    }

    public boolean assignTicketToAgent(int ticketId, int agentId, int adminId) {
        return ticketService.assignTicket(ticketId, agentId, adminId);
    }

    public int bulkAutoAssign(List<Integer> ticketIds, int adminId) {
        int count = 0;
        for (int id : ticketIds) {
            if (agentService.autoAssignTicket(id, adminId)) {
                count++;
            }
        }
        return count;
    }

    public boolean forceCloseTicket(int ticketId, int adminId, String reason) {
        System.out.println("Admin force closes #" + ticketId + " Reason: " + reason);
        return ticketService.closeTicket(ticketId, adminId);
    }

    public boolean deleteTicket(int ticketId) {
        return ticketService.deleteTicket(ticketId);
    }

    public boolean deleteUser(int userId) {
        return userService.deleteUser(userId);
    }

    public Map<User, AgentService.AgentWorkload> getAgentPerformance() {
        return agentService.getAllAgentWorkloads();
    }

    // ------------------ SYSTEM REPORT --------------------
    public String generateSystemReport() {
        SystemDashboard dashboard = getSystemDashboard();
        if (dashboard == null) return "Error generating report";

        StringBuilder sb = new StringBuilder();
        sb.append("=== HELPDESK SYSTEM REPORT ===\n\n");

        // USER STATS
        sb.append("USER STATISTICS\n---------------\n");
        sb.append("Total Users: ").append(dashboard.userStats.totalUsers).append("\n");
        sb.append("Admins: ").append(dashboard.userStats.adminCount).append("\n");
        sb.append("Agents: ").append(dashboard.userStats.agentCount).append("\n");
        sb.append("Regular Users: ").append(dashboard.userStats.userCount).append("\n\n");

        // TICKET STATS
        sb.append("TICKET STATISTICS\n------------------\n");
        sb.append("Total Tickets: ").append(dashboard.ticketStats.totalTickets).append("\n");
        sb.append("Open: ").append(dashboard.ticketStats.openTickets).append("\n");
        sb.append("In Progress: ").append(dashboard.ticketStats.inProgressTickets).append("\n");
        sb.append("Resolved: ").append(dashboard.ticketStats.resolvedTickets).append("\n");
        sb.append("Closed: ").append(dashboard.ticketStats.closedTickets).append("\n\n");

        // PRIORITY
        sb.append("PRIORITY DISTRIBUTION\n----------------------\n");
        dashboard.priorityDistribution.forEach((k, v) ->
                sb.append(k.getDisplayName()).append(": ").append(v).append("\n")
        );
        sb.append("\n");

        // AGENT PERFORMANCE
        sb.append("AGENT PERFORMANCE\n------------------\n");
        Map<User, AgentService.AgentWorkload> perf = getAgentPerformance();
        for (var e : perf.entrySet()) {
            sb.append(e.getKey().getUsername()).append(": ")
                    .append(e.getValue().toString()).append("\n");
        }

        return sb.toString();
    }

    // ------------------ FILTERS --------------------
    public List<Ticket> getTicketsByStatus(Status status) {
        return ticketService.getAllTickets().stream()
                .filter(t -> Status.fromString(t.getStatus()) == status)
                .toList();
    }

    public List<Ticket> getTicketsByPriority(Priority priority) {
        return ticketService.getAllTickets().stream()
                .filter(t -> Priority.fromString(t.getPriority()) == priority)
                .toList();
    }

    // ------------------ DASHBOARD WRAPPER --------------------
    public static class SystemDashboard {
        public final UserService.UserStats userStats;
        public final TicketService.TicketStats ticketStats;
        public final Map<Priority, Integer> priorityDistribution;

        public SystemDashboard(UserService.UserStats us,
                               TicketService.TicketStats ts,
                               Map<Priority, Integer> pr) {
            this.userStats = us;
            this.ticketStats = ts;
            this.priorityDistribution = pr;
        }
    }
}
