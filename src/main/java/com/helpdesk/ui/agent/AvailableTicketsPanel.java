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

/**
 * Panel showing unassigned tickets that agents can claim/pick up
 * Save this file as: src/main/java/com/helpdesk/ui/agent/AvailableTicketsPanel.java
 */
public class AvailableTicketsPanel extends VBox {

    private User currentUser;
    private TicketService ticketService;
    private VBox ticketsContainer;
    private Label ticketCountLabel;
    private ComboBox<String> priorityFilter;
    private ComboBox<String> categoryFilter;
    private Runnable onTicketAssigned;

    public AvailableTicketsPanel(User currentUser) {
        this.currentUser = currentUser;
        this.ticketService = new TicketService();
        initializeUI();
        loadTickets();
    }

    public void setOnTicketAssigned(Runnable callback) {
        this.onTicketAssigned = callback;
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
        Label titleLabel = new Label("Available Tickets");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        Label subtitleLabel = new Label("Unassigned tickets waiting to be picked up");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        ticketCountLabel = new Label("Loading...");
        ticketCountLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14px; -fx-font-weight: bold;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel, ticketCountLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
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

        priorityFilter = new ComboBox<>();
        priorityFilter.getItems().addAll("All Priority", "URGENT", "HIGH", "MEDIUM", "LOW");
        priorityFilter.setValue("All Priority");
        priorityFilter.setOnAction(e -> applyFilters());

        categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll("All Categories", "Technical", "Billing", "Account", "General", "Other");
        categoryFilter.setValue("All Categories");
        categoryFilter.setOnAction(e -> applyFilters());

        Button clearBtn = new Button("Clear Filters");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 5;");
        clearBtn.setOnAction(e -> {
            priorityFilter.setValue("All Priority");
            categoryFilter.setValue("All Categories");
            loadTickets();
        });

        filterBox.getChildren().addAll(filterLabel, priorityFilter, categoryFilter, clearBtn);
        return filterBox;
    }

    public void refresh() {
        loadTickets();
    }

    private void loadTickets() {
        Platform.runLater(() -> {
            ticketsContainer.getChildren().clear();

            try {
                List<Ticket> tickets = ticketService.getUnassignedTickets();
                System.out.println("DEBUG AvailableTicketsPanel: Found " + tickets.size() + " unassigned tickets");

                if (tickets.isEmpty()) {
                    showEmptyState();
                } else {
                    ticketCountLabel.setText(tickets.size() + " ticket(s) available for pickup");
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
                List<Ticket> tickets = ticketService.getUnassignedTickets();

                String selectedPriority = priorityFilter.getValue();
                String selectedCategory = categoryFilter.getValue();

                List<Ticket> filteredTickets = tickets.stream()
                        .filter(t -> "All Priority".equals(selectedPriority) ||
                                (t.getPriority() != null && t.getPriority().equalsIgnoreCase(selectedPriority)))
                        .filter(t -> "All Categories".equals(selectedCategory) ||
                                (t.getCategory() != null && t.getCategory().equalsIgnoreCase(selectedCategory)))
                        .toList();

                if (filteredTickets.isEmpty()) {
                    showEmptyState();
                    ticketCountLabel.setText("No tickets match filters");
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

        // Top row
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

        Label newBadge = new Label("⭐ NEW");
        newBadge.setPadding(new Insets(4, 10, 4, 10));
        newBadge.setStyle("-fx-background-color: #9b59b620; -fx-text-fill: #9b59b6; " +
                "-fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(ticket.getStatus() != null ? ticket.getStatus() : "OPEN");
        statusBadge.setPadding(new Insets(5, 15, 5, 15));
        statusBadge.setStyle("-fx-background-color: " + getStatusColor(ticket.getStatus()) + "; " +
                "-fx-text-fill: white; -fx-background-radius: 12; -fx-font-size: 12px;");

        topRow.getChildren().addAll(idLabel, priorityBadge, newBadge, spacer, statusBadge);

        // Title
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        titleLabel.setWrapText(true);

        // Description
        String desc = ticket.getDescription();
        if (desc != null && desc.length() > 150) {
            desc = desc.substring(0, 150) + "...";
        }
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
                "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand;");
        viewBtn.setOnAction(e -> openTicketDetails(ticket));

        Button claimBtn = new Button("🎫 Claim Ticket");
        claimBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-weight: bold;");
        claimBtn.setOnAction(e -> claimTicket(ticket));

        bottomRow.getChildren().addAll(categoryLabel, dateLabel, bottomSpacer, viewBtn, claimBtn);

        card.getChildren().addAll(topRow, titleLabel, descLabel, bottomRow);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #f0fff0; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(39,174,96,0.2), 12, 0, 0, 5); -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3);"));

        return card;
    }

    private void claimTicket(Ticket ticket) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Claim Ticket");
        confirm.setHeaderText("Claim Ticket #" + ticket.getTicketId() + "?");
        confirm.setContentText("This ticket will be assigned to you.\n\nTitle: " + ticket.getTitle());

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    boolean success = ticketService.assignTicket(
                            ticket.getTicketId(),
                            currentUser.getUserId(),
                            currentUser.getUserId()
                    );

                    if (success) {
                        showSuccessAlert("Ticket #" + ticket.getTicketId() + " assigned to you!");
                        refresh();
                        if (onTicketAssigned != null) {
                            onTicketAssigned.run();
                        }
                    } else {
                        showErrorAlert("Failed to claim ticket.");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showErrorAlert("Error: " + e.getMessage());
                }
            }
        });
    }

    private void openTicketDetails(Ticket ticket) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ticket Details");
        alert.setHeaderText("Ticket #" + ticket.getTicketId());
        alert.setContentText("Title: " + ticket.getTitle() + "\n" +
                "Status: " + ticket.getStatus() + "\n" +
                "Priority: " + ticket.getPriority() + "\n" +
                "Category: " + ticket.getCategory() + "\n\n" +
                "Description:\n" + ticket.getDescription());
        alert.showAndWait();
    }

    private void showEmptyState() {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(50));

        Label emptyIcon = new Label("✅");
        emptyIcon.setFont(Font.font(48));

        Label emptyLabel = new Label("No tickets available");
        emptyLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 18));
        emptyLabel.setTextFill(Color.web("#27ae60"));

        emptyBox.getChildren().addAll(emptyIcon, emptyLabel);
        ticketsContainer.getChildren().add(emptyBox);
        ticketCountLabel.setText("0 tickets available");
    }

    private void showErrorState() {
        Label errorLabel = new Label("⚠️ Error loading tickets");
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 16px;");
        ticketsContainer.getChildren().add(errorLabel);
        ticketCountLabel.setText("Error");
    }

    private void showSuccessAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showErrorAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(msg);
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