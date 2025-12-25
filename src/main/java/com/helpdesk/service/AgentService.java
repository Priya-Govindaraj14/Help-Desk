package com.helpdesk.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.helpdesk.dao.impl.TicketDAO;
import com.helpdesk.dao.impl.UserDAO;
import com.helpdesk.database.DatabaseConnection;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;

public class AgentService {
    private TicketDAO ticketDAO;
    private UserDAO userDAO;
    private TicketService ticketService;

    public AgentService() {
        try {
            Connection conn = DatabaseConnection.getStaticConnection();
            this.ticketDAO = new TicketDAO(conn);
            this.userDAO = new UserDAO(conn);
            this.ticketService = new TicketService();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize AgentService", e);
        }
    }

    public Map<User, AgentWorkload> getAllAgentWorkloads() {
        Map<User, AgentWorkload> workloadMap = new HashMap<>();
        try {
            List<User> agents = userDAO.findByRole("AGENT");

            for (User agent : agents) {
                List<Ticket> tickets = ticketDAO.findByAgentId(agent.getUserId());
                int assignedTickets = tickets.size();
                int open = (int) tickets.stream().filter(t -> "OPEN".equals(t.getStatus())).count();
                int inProgress = (int) tickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
                int resolved = (int) tickets.stream().filter(t -> "RESOLVED".equals(t.getStatus())).count();

                AgentWorkload workload = new AgentWorkload(
                        agent.getUserId(),
                        agent.getUsername(),
                        assignedTickets,
                        open,
                        inProgress,
                        resolved
                );
                workloadMap.put(agent, workload);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return workloadMap;
    }

    public boolean autoAssignTicket(Integer ticketId, int adminId) {
        try {
            Map<User, AgentWorkload> workloads = getAllAgentWorkloads();
            
            // Find agent with minimum workload
            User selectedAgent = null;
            int minWorkload = Integer.MAX_VALUE;
            
            for (Map.Entry<User, AgentWorkload> entry : workloads.entrySet()) {
                if (entry.getValue().assignedTickets < minWorkload) {
                    minWorkload = entry.getValue().assignedTickets;
                    selectedAgent = entry.getKey();
                }
            }
            
            if (selectedAgent != null) {
                return ticketService.assignTicket(ticketId, selectedAgent.getUserId(), adminId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Inner class
    public static class AgentWorkload {
        public int agentId;
        public String agentName;
        public int assignedTickets;
        public int openTickets;
        public int inProgressTickets;
        public int resolvedTickets;

        public AgentWorkload(int agentId, String agentName, int assignedTickets,
                             int openTickets, int inProgressTickets, int resolvedTickets) {
            this.agentId = agentId;
            this.agentName = agentName;
            this.assignedTickets = assignedTickets;
            this.openTickets = openTickets;
            this.inProgressTickets = inProgressTickets;
            this.resolvedTickets = resolvedTickets;
        }

        @Override
        public String toString() {
            return String.format("Agent: %s, Assigned: %d, Open: %d, In Progress: %d, Resolved: %d",
                    agentName, assignedTickets, openTickets, inProgressTickets, resolvedTickets);
        }
    }
}