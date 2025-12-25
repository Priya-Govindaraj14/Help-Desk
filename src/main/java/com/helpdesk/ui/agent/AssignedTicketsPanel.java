package com.helpdesk.ui.agent;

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

public class AssignedTicketsPanel extends VBox {

    private User currentUser;
    private TicketService ticketService;
    private String notes; // To store notes from dialog
    private VBox ticketsContainer;
    private Label ticketCountLabel;
    private ComboBox<String> statusFilter;
    private ComboBox<String> priorityFilter;

    public AssignedTicketsPanel(User currentUser) {
        this.currentUser = currentUser;
        this.ticketService = new TicketService();
        initializeUI();
        loadTickets();
    }

    private void initializeUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        // Header Section
        HBox header = createHeader();

        // Filter Section
        HBox filterSection = createFilterSection();

        // Tickets Container wrapped in ScrollPane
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
        Label titleLabel = new Label("My Assigned Tickets");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        ticketCountLabel = new Label("Loading...");
        ticketCountLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, ticketCountLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; " +
                "-fx-cursor: hand;");
        refreshBtn.setOnAction(e -> refresh());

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
        statusFilter.setStyle("-fx-font-size: 13px;");
        statusFilter.setOnAction(e -> applyFilters());

        priorityFilter = new ComboBox<>();
        priorityFilter.getItems().addAll("All Priority", "URGENT", "HIGH", "MEDIUM", "LOW");
        priorityFilter.setValue("All Priority");
        priorityFilter.setStyle("-fx-font-size: 13px;");
        priorityFilter.setOnAction(e -> applyFilters());

        Button clearBtn = new Button("Clear Filters");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 5;");
        clearBtn.setOnAction(e -> {
            statusFilter.setValue("All Status");
            priorityFilter.setValue("All Priority");
            loadTickets();
        });

        filterBox.getChildren().addAll(filterLabel, statusFilter, priorityFilter, clearBtn);
        return filterBox;
    }

    public void refresh() {
        loadTickets();
    }

    private void loadTickets() {
        Platform.runLater(() -> {
            ticketsContainer.getChildren().clear();

            try {
                List<Ticket> tickets = ticketService.getAgentTickets(currentUser.getUserId());

                if (tickets.isEmpty()) {
                    showEmptyState();
                } else {
                    ticketCountLabel.setText(tickets.size() + " ticket(s) assigned to you");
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
                List<Ticket> tickets = ticketService.getAgentTickets(currentUser.getUserId());

                String selectedStatus = statusFilter.getValue();
                String selectedPriority = priorityFilter.getValue();

                List<Ticket> filteredTickets = tickets.stream()
                        .filter(t -> "All Status".equals(selectedStatus) ||
                                (t.getStatus() != null && t.getStatus().equalsIgnoreCase(selectedStatus)))
                        .filter(t -> "All Priority".equals(selectedPriority) ||
                                (t.getPriority() != null && t.getPriority().equalsIgnoreCase(selectedPriority)))
                        .toList();

                if (filteredTickets.isEmpty()) {
                    showEmptyState();
                    ticketCountLabel.setText("No tickets match the selected filters");
                } else {
                    ticketCountLabel.setText(filteredTickets.size() + " ticket(s) found");
                    for (Ticket ticket : filteredTickets) {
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
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3);");

        // Top row: ID, Priority, Status
        HBox topRow = new HBox(15);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label("#" + ticket.getTicketId());
        idLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-font-size: 14px;");

        Label priorityBadge = new Label(getPriorityIcon(ticket.getPriority()) + " " + 
                (ticket.getPriority() != null ? ticket.getPriority() : "N/A"));
        priorityBadge.setPadding(new Insets(4, 10, 4, 10));
        priorityBadge.setStyle("-fx-background-color: " + getPriorityColor(ticket.getPriority()) + "20; " +
                "-fx-text-fill: " + getPriorityColor(ticket.getPriority()) + "; " +
                "-fx-background-radius: 12; -fx-font-size: 12px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(ticket.getStatus() != null ? ticket.getStatus() : "N/A");
        statusBadge.setPadding(new Insets(5, 15, 5, 15));
        statusBadge.setStyle("-fx-background-color: " + getStatusColor(ticket.getStatus()) + "; " +
                "-fx-text-fill: white; -fx-background-radius: 12; -fx-font-size: 12px;");

        topRow.getChildren().addAll(idLabel, priorityBadge, spacer, statusBadge);

        // Title
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        titleLabel.setWrapText(true);

        // Description preview
        String description = ticket.getDescription();
        if (description != null && description.length() > 150) {
            description = description.substring(0, 150) + "...";
        }
        Label descLabel = new Label(description != null ? description : "No description provided");
        descLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
        descLabel.setWrapText(true);

        // Bottom row: Category, Created date, Actions
        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        String category = ticket.getCategory() != null ? ticket.getCategory() : "General";
        Label categoryLabel = new Label("📁 " + category);
        categoryLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");

        Label dateLabel = new Label("📅 " + (ticket.getCreatedAt() != null ? 
                ticket.getCreatedAt().toString() : "N/A"));
        dateLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        Button viewBtn = new Button("View Details");
        viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand;");
        viewBtn.setOnAction(e -> openTicketDetails(ticket));

        Button updateBtn = new Button("Update Status");
        updateBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand;");
        updateBtn.setOnAction(e -> showUpdateStatusDialog(ticket));

        bottomRow.getChildren().addAll(categoryLabel, dateLabel, bottomSpacer, viewBtn, updateBtn);

        card.getChildren().addAll(topRow, titleLabel, descLabel, bottomRow);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #fafbfc; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0, 0, 5); -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3);"));

        return card;
    }

    private void showEmptyState() {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(50));

        Label emptyIcon = new Label("📋");
        emptyIcon.setFont(Font.font(48));

        Label emptyLabel = new Label("No tickets assigned to you");
        emptyLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 18));
        emptyLabel.setTextFill(Color.web("#7f8c8d"));

        Label emptySubLabel = new Label("Check the Available Tickets section to pick up new tickets");
        emptySubLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");

        emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptySubLabel);
        ticketsContainer.getChildren().add(emptyBox);
        ticketCountLabel.setText("0 tickets assigned");
    }

    private void showErrorState() {
        VBox errorBox = new VBox(15);
        errorBox.setAlignment(Pos.CENTER);
        errorBox.setPadding(new Insets(50));

        Label errorIcon = new Label("⚠️");
        errorIcon.setFont(Font.font(48));

        Label errorLabel = new Label("Error loading tickets");
        errorLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 18));
        errorLabel.setTextFill(Color.web("#e74c3c"));

        Button retryBtn = new Button("Retry");
        retryBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 25; -fx-background-radius: 8;");
        retryBtn.setOnAction(e -> refresh());

        errorBox.getChildren().addAll(errorIcon, errorLabel, retryBtn);
        ticketsContainer.getChildren().add(errorBox);
        ticketCountLabel.setText("Error loading tickets");
    }

    private void openTicketDetails(Ticket ticket) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ticket Details");
        alert.setHeaderText("Ticket #" + ticket.getTicketId() + " - " + ticket.getTitle());

        StringBuilder content = new StringBuilder();
        content.append("Status: ").append(ticket.getStatus()).append("\n");
        content.append("Priority: ").append(ticket.getPriority()).append("\n");
        content.append("Category: ").append(ticket.getCategory() != null ? ticket.getCategory() : "N/A").append("\n");
        content.append("Created: ").append(ticket.getCreatedAt() != null ? ticket.getCreatedAt().toString() : "N/A").append("\n\n");
        content.append("Description:\n").append(ticket.getDescription() != null ? ticket.getDescription() : "No description");

        alert.setContentText(content.toString());
        alert.showAndWait();
    }

    private void showUpdateStatusDialog(Ticket ticket) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Update Ticket Status");
        dialog.setHeaderText("Update status for Ticket #" + ticket.getTicketId());

        ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
        statusCombo.setValue(ticket.getStatus() != null ? ticket.getStatus() : "OPEN");
        statusCombo.setPrefWidth(200);

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Add notes (optional)...");
        notesArea.setPrefRowCount(3);

        content.getChildren().addAll(
                new Label("New Status:"), statusCombo,
                new Label("Notes:"), notesArea
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                notes = notesArea.getText();
                return statusCombo.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(newStatus -> {
            try {
                // Use correct method signature: updateTicketStatus(ticketId, newStatus, changedBy, comment)
                ticketService.updateTicketStatus(
                    ticket.getTicketId(), 
                    newStatus, 
                    currentUser.getUserId(), 
                    notes != null && !notes.isEmpty() ? notes : "Status updated by agent"
                );
                refresh();
                showSuccessAlert("Status updated successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                showErrorAlert("Failed to update status: " + e.getMessage());
            }
        });
    }

    private void showSuccessAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getPriorityIcon(String priority) {
        if (priority == null) return "⚪";
        return switch (priority.toUpperCase()) {
            case "URGENT" -> "🔴";
            case "HIGH" -> "🟠";
            case "MEDIUM" -> "🟡";
            case "LOW" -> "🟢";
            default -> "⚪";
        };
    }

    private String getPriorityColor(String priority) {
        if (priority == null) return "#95a5a6";
        return switch (priority.toUpperCase()) {
            case "URGENT" -> "#e74c3c";
            case "HIGH" -> "#e67e22";
            case "MEDIUM" -> "#f1c40f";
            case "LOW" -> "#27ae60";
            default -> "#95a5a6";
        };
    }

    private String getStatusColor(String status) {
        if (status == null) return "#3498db";
        return switch (status.toUpperCase()) {
            case "OPEN" -> "#e74c3c";
            case "IN_PROGRESS" -> "#f39c12";
            case "RESOLVED" -> "#27ae60";
            case "CLOSED" -> "#95a5a6";
            default -> "#3498db";
        };
    }
}