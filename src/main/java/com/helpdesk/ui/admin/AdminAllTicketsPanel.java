package com.helpdesk.ui.admin;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.TicketService;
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
 * Panel for Admin to view ALL tickets in the system
 * Save as: src/main/java/com/helpdesk/ui/admin/AdminAllTicketsPanel.java
 */
public class AdminAllTicketsPanel extends VBox {

    private User currentUser;
    private TicketService ticketService;
    private Runnable onRefresh;
    private VBox ticketsContainer;
    private Label ticketCountLabel;
    private ComboBox<String> statusFilter;
    private ComboBox<String> priorityFilter;
    private ComboBox<String> assignmentFilter;

    public AdminAllTicketsPanel(User currentUser, TicketService ticketService, Runnable onRefresh) {
        this.currentUser = currentUser;
        this.ticketService = ticketService;
        this.onRefresh = onRefresh;
        initializeUI();
        loadTickets();
    }

    private void initializeUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        HBox header = createHeader();
        HBox filterSection = createFilterSection();

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f5f5; -fx-background-color: #f5f5f5;");

        ticketsContainer = new VBox(15);
        ticketsContainer.setPadding(new Insets(10, 0, 10, 0));
        scrollPane.setContent(ticketsContainer);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        this.getChildren().addAll(header, filterSection, scrollPane);
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("All Tickets");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        ticketCountLabel = new Label("Loading...");
        ticketCountLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, ticketCountLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> loadTickets());

        header.getChildren().addAll(titleBox, spacer, refreshBtn);
        return header;
    }

    private HBox createFilterSection() {
        HBox filterBox = new HBox(15);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        filterBox.setPadding(new Insets(15));
        filterBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        Label filterLabel = new Label("Filters:");
        filterLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Status", "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
        statusFilter.setValue("All Status");
        statusFilter.setOnAction(e -> applyFilters());

        priorityFilter = new ComboBox<>();
        priorityFilter.getItems().addAll("All Priority", "URGENT", "HIGH", "MEDIUM", "LOW");
        priorityFilter.setValue("All Priority");
        priorityFilter.setOnAction(e -> applyFilters());

        assignmentFilter = new ComboBox<>();
        assignmentFilter.getItems().addAll("All Tickets", "Assigned", "Unassigned");
        assignmentFilter.setValue("All Tickets");
        assignmentFilter.setOnAction(e -> applyFilters());

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 8 15; -fx-background-radius: 5;");
        clearBtn.setOnAction(e -> {
            statusFilter.setValue("All Status");
            priorityFilter.setValue("All Priority");
            assignmentFilter.setValue("All Tickets");
            loadTickets();
        });

        filterBox.getChildren().addAll(filterLabel, statusFilter, priorityFilter, assignmentFilter, clearBtn);
        return filterBox;
    }

    private void loadTickets() {
        Platform.runLater(() -> {
            ticketsContainer.getChildren().clear();

            try {
                List<Ticket> tickets = ticketService.getAllTickets();
                System.out.println("DEBUG AdminAllTickets: Found " + tickets.size() + " total tickets");

                if (tickets.isEmpty()) {
                    showEmptyState();
                } else {
                    ticketCountLabel.setText(tickets.size() + " ticket(s) in system");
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

    private void applyFilters() {
        Platform.runLater(() -> {
            ticketsContainer.getChildren().clear();

            try {
                List<Ticket> tickets = ticketService.getAllTickets();

                String selectedStatus = statusFilter.getValue();
                String selectedPriority = priorityFilter.getValue();
                String selectedAssignment = assignmentFilter.getValue();

                List<Ticket> filtered = tickets.stream()
                        .filter(t -> "All Status".equals(selectedStatus) ||
                                (t.getStatus() != null && t.getStatus().equalsIgnoreCase(selectedStatus)))
                        .filter(t -> "All Priority".equals(selectedPriority) ||
                                (t.getPriority() != null && t.getPriority().equalsIgnoreCase(selectedPriority)))
                        .filter(t -> {
                            if ("All Tickets".equals(selectedAssignment)) return true;
                            if ("Assigned".equals(selectedAssignment)) return t.getAgentId() != null;
                            if ("Unassigned".equals(selectedAssignment)) return t.getAgentId() == null;
                            return true;
                        })
                        .toList();

                if (filtered.isEmpty()) {
                    showEmptyState();
                    ticketCountLabel.setText("No tickets match filters");
                } else {
                    ticketCountLabel.setText(filtered.size() + " ticket(s) found");
                    for (Ticket ticket : filtered) {
                        ticketsContainer.getChildren().add(createTicketCard(ticket));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private VBox createTicketCard(Ticket ticket) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3);");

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

        // Assignment indicator
        Label assignmentBadge;
        if (ticket.getAgentId() != null) {
            assignmentBadge = new Label("👤 Agent #" + ticket.getAgentId());
            assignmentBadge.setStyle("-fx-background-color: #27ae6020; -fx-text-fill: #27ae60; " +
                    "-fx-padding: 4 10; -fx-background-radius: 12; -fx-font-size: 11px;");
        } else {
            assignmentBadge = new Label("⚠️ Unassigned");
            assignmentBadge.setStyle("-fx-background-color: #e74c3c20; -fx-text-fill: #e74c3c; " +
                    "-fx-padding: 4 10; -fx-background-radius: 12; -fx-font-size: 11px;");
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(ticket.getStatus() != null ? ticket.getStatus() : "OPEN");
        statusBadge.setPadding(new Insets(5, 15, 5, 15));
        statusBadge.setStyle("-fx-background-color: " + getStatusColor(ticket.getStatus()) + "; " +
                "-fx-text-fill: white; -fx-background-radius: 12;");

        topRow.getChildren().addAll(idLabel, priorityBadge, assignmentBadge, spacer, statusBadge);

        // Title
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        titleLabel.setWrapText(true);

        // Description
        String desc = ticket.getDescription();
        if (desc != null && desc.length() > 120) desc = desc.substring(0, 120) + "...";
        Label descLabel = new Label(desc != null ? desc : "No description");
        descLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
        descLabel.setWrapText(true);

        // Bottom row
        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Label categoryLabel = new Label("📁 " + (ticket.getCategory() != null ? ticket.getCategory() : "General"));
        categoryLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");

        Label userLabel = new Label("👤 User #" + ticket.getUserId());
        userLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        Button viewBtn = new Button("View");
        viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 8 15; -fx-background-radius: 6;");
        viewBtn.setOnAction(e -> showTicketDetails(ticket));

        Button updateBtn = new Button("Update Status");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 8 15; -fx-background-radius: 6;");
        updateBtn.setOnAction(e -> showUpdateStatusDialog(ticket));

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 8 15; -fx-background-radius: 6;");
        deleteBtn.setOnAction(e -> deleteTicket(ticket));

        bottomRow.getChildren().addAll(categoryLabel, userLabel, bottomSpacer, viewBtn, updateBtn, deleteBtn);

        card.getChildren().addAll(topRow, titleLabel, descLabel, bottomRow);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #fafbfc; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0, 0, 5); -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3);"));

        return card;
    }

    private void showTicketDetails(Ticket ticket) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ticket Details");
        alert.setHeaderText("Ticket #" + ticket.getTicketId());
        alert.setContentText("Title: " + ticket.getTitle() + "\n" +
                "Status: " + ticket.getStatus() + "\n" +
                "Priority: " + ticket.getPriority() + "\n" +
                "Category: " + ticket.getCategory() + "\n" +
                "User ID: " + ticket.getUserId() + "\n" +
                "Agent ID: " + (ticket.getAgentId() != null ? ticket.getAgentId() : "Unassigned") + "\n\n" +
                "Description:\n" + ticket.getDescription());
        alert.showAndWait();
    }

    private void showUpdateStatusDialog(Ticket ticket) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Update Ticket Status");
        dialog.setHeaderText("Update Ticket #" + ticket.getTicketId());

        ButtonType updateType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
        statusCombo.setValue(ticket.getStatus());

        content.getChildren().addAll(new Label("New Status:"), statusCombo);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(btn -> btn == updateType ? statusCombo.getValue() : null);

        dialog.showAndWait().ifPresent(newStatus -> {
            try {
                ticketService.updateTicketStatus(ticket.getTicketId(), newStatus, currentUser.getUserId(), "Updated by admin");
                showSuccess("Status updated!");
                loadTickets();
                if (onRefresh != null) onRefresh.run();
            } catch (Exception e) {
                showError("Failed: " + e.getMessage());
            }
        });
    }

    private void deleteTicket(Ticket ticket) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Ticket");
        confirm.setHeaderText("Delete Ticket #" + ticket.getTicketId() + "?");
        confirm.setContentText("This action cannot be undone.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (ticketService.deleteTicket(ticket.getTicketId())) {
                    showSuccess("Ticket deleted!");
                    loadTickets();
                    if (onRefresh != null) onRefresh.run();
                } else {
                    showError("Failed to delete ticket.");
                }
            }
        });
    }

    private void showEmptyState() {
        Label emptyLabel = new Label("📋 No tickets found");
        emptyLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 18));
        emptyLabel.setTextFill(Color.web("#95a5a6"));
        ticketsContainer.getChildren().add(emptyLabel);
        ticketCountLabel.setText("0 tickets");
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