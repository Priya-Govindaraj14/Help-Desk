package com.helpdesk.ui.admin;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.AdminService;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Panel for Admin to view and assign UNASSIGNED tickets
 * Save as: src/main/java/com/helpdesk/ui/admin/AdminUnassignedTicketsPanel.java
 */
public class AdminUnassignedTicketsPanel extends VBox {

    private User currentUser;
    private TicketService ticketService;
    private AdminService adminService;
    private UserService userService;
    private Runnable onRefresh;
    private VBox ticketsContainer;
    private Label ticketCountLabel;

    public AdminUnassignedTicketsPanel(User currentUser, TicketService ticketService, 
                                        AdminService adminService, Runnable onRefresh) {
        this.currentUser = currentUser;
        this.ticketService = ticketService;
        this.adminService = adminService;
        this.userService = new UserService();
        this.onRefresh = onRefresh;
        initializeUI();
        loadTickets();
    }

    private void initializeUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        HBox header = createHeader();

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f5f5; -fx-background-color: #f5f5f5;");

        ticketsContainer = new VBox(15);
        ticketsContainer.setPadding(new Insets(10, 0, 10, 0));
        scrollPane.setContent(ticketsContainer);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        this.getChildren().addAll(header, scrollPane);
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("Unassigned Tickets");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        Label subtitleLabel = new Label("Tickets waiting to be assigned to agents");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        ticketCountLabel = new Label("Loading...");
        ticketCountLabel.setStyle("-fx-text-fill: #9b59b6; -fx-font-size: 14px; -fx-font-weight: bold;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel, ticketCountLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> loadTickets());

        Button autoAssignBtn = new Button("🤖 Auto-Assign All");
        autoAssignBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        autoAssignBtn.setOnAction(e -> autoAssignAll());

        header.getChildren().addAll(titleBox, spacer, refreshBtn, autoAssignBtn);
        return header;
    }

    private void loadTickets() {
        Platform.runLater(() -> {
            ticketsContainer.getChildren().clear();

            try {
                List<Ticket> tickets = ticketService.getUnassignedTickets();
                System.out.println("DEBUG AdminUnassigned: Found " + tickets.size() + " unassigned tickets");

                if (tickets.isEmpty()) {
                    showEmptyState();
                } else {
                    ticketCountLabel.setText(tickets.size() + " ticket(s) waiting for assignment");
                    for (Ticket ticket : tickets) {
                        ticketsContainer.getChildren().add(createTicketCard(ticket));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                showErrorState();
            }
        });
    }

    private VBox createTicketCard(Ticket ticket) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3); " +
                "-fx-border-color: #9b59b6; -fx-border-width: 0 0 0 4; -fx-border-radius: 12;");

        // Top row
        HBox topRow = new HBox(15);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label("#" + ticket.getTicketId());
        idLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-font-size: 14px;");

        Label priorityBadge = new Label(getPriorityIcon(ticket.getPriority()) + " " +
                (ticket.getPriority() != null ? ticket.getPriority() : "N/A"));
        priorityBadge.setPadding(new Insets(4, 10, 4, 10));
        priorityBadge.setStyle("-fx-background-color: " + getPriorityColor(ticket.getPriority()) + "20; " +
                "-fx-text-fill: " + getPriorityColor(ticket.getPriority()) + "; -fx-background-radius: 12;");

        Label unassignedBadge = new Label("⚠️ UNASSIGNED");
        unassignedBadge.setPadding(new Insets(4, 10, 4, 10));
        unassignedBadge.setStyle("-fx-background-color: #e74c3c20; -fx-text-fill: #e74c3c; " +
                "-fx-background-radius: 12; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(ticket.getStatus() != null ? ticket.getStatus() : "OPEN");
        statusBadge.setPadding(new Insets(5, 15, 5, 15));
        statusBadge.setStyle("-fx-background-color: " + getStatusColor(ticket.getStatus()) + "; " +
                "-fx-text-fill: white; -fx-background-radius: 12;");

        topRow.getChildren().addAll(idLabel, priorityBadge, unassignedBadge, spacer, statusBadge);

        // Title
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        titleLabel.setWrapText(true);

        // Description
        String desc = ticket.getDescription();
        if (desc != null && desc.length() > 150) desc = desc.substring(0, 150) + "...";
        Label descLabel = new Label(desc != null ? desc : "No description");
        descLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
        descLabel.setWrapText(true);

        // Bottom row
        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Label categoryLabel = new Label("📁 " + (ticket.getCategory() != null ? ticket.getCategory() : "General"));
        categoryLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");

        Label dateLabel = new Label("📅 " + (ticket.getCreatedAt() != null ?
                ticket.getCreatedAt().toLocalDate().toString() : "N/A"));
        dateLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        Button viewBtn = new Button("View Details");
        viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand;");
        viewBtn.setOnAction(e -> showTicketDetails(ticket));

        Button assignBtn = new Button("👤 Assign to Agent");
        assignBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; " +
                "-fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-weight: bold;");
        assignBtn.setOnAction(e -> showAssignDialog(ticket));

        Button autoAssignBtn = new Button("🤖 Auto");
        autoAssignBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                "-fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand;");
        autoAssignBtn.setOnAction(e -> autoAssignTicket(ticket));

        bottomRow.getChildren().addAll(categoryLabel, dateLabel, bottomSpacer, viewBtn, assignBtn, autoAssignBtn);

        card.getChildren().addAll(topRow, titleLabel, descLabel, bottomRow);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #f8f4ff; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(155,89,182,0.2), 12, 0, 0, 5); " +
                "-fx-border-color: #9b59b6; -fx-border-width: 0 0 0 4; -fx-border-radius: 12; -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3); " +
                "-fx-border-color: #9b59b6; -fx-border-width: 0 0 0 4; -fx-border-radius: 12;"));

        return card;
    }

    private void showAssignDialog(Ticket ticket) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Assign Ticket");
        dialog.setHeaderText("Assign Ticket #" + ticket.getTicketId() + " to an Agent");

        ButtonType assignType = new ButtonType("Assign", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(assignType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label ticketInfo = new Label("Title: " + ticket.getTitle());
        ticketInfo.setWrapText(true);

        // Get available agents
        ComboBox<String> agentCombo = new ComboBox<>();
        try {
            List<User> agents = userService.getUsersByRole("AGENT");
            for (User agent : agents) {
                agentCombo.getItems().add(agent.getUserId() + " - " + agent.getFullName());
            }
            if (!agents.isEmpty()) {
                agentCombo.setValue(agentCombo.getItems().get(0));
            }
        } catch (Exception e) {
            e.printStackTrace();
            agentCombo.getItems().add("No agents available");
        }

        content.getChildren().addAll(ticketInfo, new Label("Select Agent:"), agentCombo);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(btn -> {
            if (btn == assignType && agentCombo.getValue() != null) {
                String selected = agentCombo.getValue();
                if (selected.contains(" - ")) {
                    return Integer.parseInt(selected.split(" - ")[0]);
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(agentId -> {
            if (ticketService.assignTicket(ticket.getTicketId(), agentId, currentUser.getUserId())) {
                showSuccess("Ticket assigned to Agent #" + agentId + "!");
                loadTickets();
                if (onRefresh != null) onRefresh.run();
            } else {
                showError("Failed to assign ticket.");
            }
        });
    }

    private void autoAssignTicket(Ticket ticket) {
        if (adminService.assignTicketToAgent(ticket.getTicketId(), 0, currentUser.getUserId())) {
            // If direct assignment fails, try auto-assign
        }
        
        // Use the AgentService auto-assign logic
        try {
            List<User> agents = userService.getUsersByRole("AGENT");
            if (agents.isEmpty()) {
                showError("No agents available for assignment.");
                return;
            }
            
            // Find agent with least tickets (simple load balancing)
            User selectedAgent = agents.get(0);
            int minTickets = Integer.MAX_VALUE;
            
            for (User agent : agents) {
                int count = ticketService.getAgentTickets(agent.getUserId()).size();
                if (count < minTickets) {
                    minTickets = count;
                    selectedAgent = agent;
                }
            }
            
            if (ticketService.assignTicket(ticket.getTicketId(), selectedAgent.getUserId(), currentUser.getUserId())) {
                showSuccess("Ticket auto-assigned to " + selectedAgent.getFullName() + "!");
                loadTickets();
                if (onRefresh != null) onRefresh.run();
            } else {
                showError("Failed to auto-assign ticket.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error: " + e.getMessage());
        }
    }

    private void autoAssignAll() {
        List<Ticket> unassigned = ticketService.getUnassignedTickets();
        if (unassigned.isEmpty()) {
            showSuccess("No unassigned tickets!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Auto-Assign All");
        confirm.setHeaderText("Auto-assign " + unassigned.size() + " tickets?");
        confirm.setContentText("Tickets will be distributed among available agents.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                List<Integer> ticketIds = unassigned.stream().map(Ticket::getTicketId).toList();
                int assigned = adminService.bulkAutoAssign(ticketIds, currentUser.getUserId());
                showSuccess("Assigned " + assigned + " out of " + unassigned.size() + " tickets!");
                loadTickets();
                if (onRefresh != null) onRefresh.run();
            }
        });
    }

    private void showTicketDetails(Ticket ticket) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ticket Details");
        alert.setHeaderText("Ticket #" + ticket.getTicketId());
        alert.setContentText("Title: " + ticket.getTitle() + "\n" +
                "Status: " + ticket.getStatus() + "\n" +
                "Priority: " + ticket.getPriority() + "\n" +
                "Category: " + ticket.getCategory() + "\n" +
                "Created by User #" + ticket.getUserId() + "\n\n" +
                "Description:\n" + ticket.getDescription());
        alert.showAndWait();
    }

    private void showEmptyState() {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(50));

        Label emptyIcon = new Label("✅");
        emptyIcon.setFont(Font.font(48));

        Label emptyLabel = new Label("All tickets are assigned!");
        emptyLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 18));
        emptyLabel.setTextFill(Color.web("#27ae60"));

        Label subLabel = new Label("No unassigned tickets waiting.");
        subLabel.setStyle("-fx-text-fill: #95a5a6;");

        emptyBox.getChildren().addAll(emptyIcon, emptyLabel, subLabel);
        ticketsContainer.getChildren().add(emptyBox);
        ticketCountLabel.setText("0 unassigned tickets");
    }

    private void showErrorState() {
        Label errorLabel = new Label("⚠️ Error loading tickets");
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");
        ticketsContainer.getChildren().add(errorLabel);
    }

    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private String getPriorityIcon(String p) {
        if (p == null) return "⚪";
        return switch (p.toUpperCase()) {
            case "URGENT" -> "🔴";
            case "HIGH" -> "🟠";
            case "MEDIUM" -> "🟡";
            case "LOW" -> "🟢";
            default -> "⚪";
        };
    }

    private String getPriorityColor(String p) {
        if (p == null) return "#95a5a6";
        return switch (p.toUpperCase()) {
            case "URGENT" -> "#e74c3c";
            case "HIGH" -> "#e67e22";
            case "MEDIUM" -> "#f1c40f";
            case "LOW" -> "#27ae60";
            default -> "#95a5a6";
        };
    }

    private String getStatusColor(String s) {
        if (s == null) return "#3498db";
        return switch (s.toUpperCase()) {
            case "OPEN" -> "#e74c3c";
            case "IN_PROGRESS" -> "#f39c12";
            case "RESOLVED" -> "#27ae60";
            case "CLOSED" -> "#95a5a6";
            default -> "#3498db";
        };
    }
}