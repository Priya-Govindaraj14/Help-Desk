package com.helpdesk.ui.user;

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
import javafx.animation.*;
import javafx.util.Duration;

import java.util.List;
import java.util.stream.Collectors;

public class ViewTicketsPanel extends VBox {
    
    private User currentUser;
    private TicketService ticketService;
    private VBox ticketsContainer;
    private Label ticketCountLabel;
    private ComboBox<String> statusFilter;
    private ComboBox<String> priorityFilter;
    private TextField searchField;

    public ViewTicketsPanel(User currentUser) {
        this.currentUser = currentUser;
        this.ticketService = new TicketService();
        initializeUI();
        loadTickets();
    }

    private void initializeUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        // Header with stats
        this.getChildren().add(createHeaderSection());
        
        // Filter and Search Section
        this.getChildren().add(createFilterSection());
        
        // Tickets Container
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        ticketsContainer = new VBox(15);
        ticketsContainer.setPadding(new Insets(10, 0, 10, 0));
        scrollPane.setContent(ticketsContainer);
        
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        this.getChildren().add(scrollPane);
    }
    
    private VBox createHeaderSection() {
        VBox header = new VBox(15);
        
        HBox titleRow = new HBox(20);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("My Support Tickets");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        
        ticketCountLabel = new Label("Loading your tickets...");
        ticketCountLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        
        titleBox.getChildren().addAll(titleLabel, ticketCountLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; " +
                "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(52,152,219,0.3), 5, 0, 0, 2);");
        refreshBtn.setOnAction(e -> loadTickets());
        
        // Hover animation
        refreshBtn.setOnMouseEntered(e -> {
            RotateTransition rt = new RotateTransition(Duration.millis(500), refreshBtn);
            rt.setByAngle(360);
            rt.play();
        });
        
        titleRow.getChildren().addAll(titleBox, spacer, refreshBtn);
        
        // Stats Cards
        HBox statsBox = createStatsCards();
        
        header.getChildren().addAll(titleRow, statsBox);
        return header;
    }
    
    private HBox createStatsCards() {
        HBox statsBox = new HBox(15);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        
        statsBox.getChildren().addAll(
            createStatCard("📋", "0", "Total", "#3498db"),
            createStatCard("🔴", "0", "Open", "#e74c3c"),
            createStatCard("🟡", "0", "In Progress", "#f39c12"),
            createStatCard("✅", "0", "Resolved", "#27ae60")
        );
        
        return statsBox;
    }
    
    private VBox createStatCard(String icon, String value, String label, String color) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; " +
                     "-fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        card.setPrefWidth(150);
        
        HBox iconValue = new HBox(8);
        iconValue.setAlignment(Pos.CENTER);
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(24));
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.web(color));
        valueLabel.setId("stat-" + label.toLowerCase().replace(" ", "-"));
        
        iconValue.getChildren().addAll(iconLabel, valueLabel);
        
        Label labelText = new Label(label);
        labelText.setFont(Font.font("Segoe UI", 13));
        labelText.setTextFill(Color.web("#7f8c8d"));
        
        card.getChildren().addAll(iconValue, labelText);
        
        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: " + color + "15; " +
                         "-fx-background-radius: 12; " +
                         "-fx-effect: dropshadow(gaussian, " + color + "40, 12, 0, 0, 4); " +
                         "-fx-cursor: hand;");
        });
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: white; " +
                         "-fx-background-radius: 12; " +
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        });
        
        return card;
    }
    
    private VBox createFilterSection() {
        VBox filterSection = new VBox(15);
        filterSection.setPadding(new Insets(20));
        filterSection.setStyle("-fx-background-color: white; " +
                              "-fx-background-radius: 12; " +
                              "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        
        Label filterTitle = new Label("🔍 Filter & Search");
        filterTitle.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 16));
        filterTitle.setTextFill(Color.web("#2c3e50"));
        
        HBox filterRow = new HBox(15);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        
        // Search field
        searchField = new TextField();
        searchField.setPromptText("Search by title or description...");
        searchField.setPrefWidth(300);
        searchField.setPrefHeight(40);
        searchField.setStyle("-fx-font-size: 13px; " +
                            "-fx-background-radius: 8; " +
                            "-fx-border-color: #dfe6e9; " +
                            "-fx-border-radius: 8; " +
                            "-fx-border-width: 2;");
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        
        // Status filter
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Status", "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
        statusFilter.setValue("All Status");
        statusFilter.setPrefHeight(40);
        statusFilter.setStyle("-fx-font-size: 13px;");
        statusFilter.setOnAction(e -> applyFilters());
        
        // Priority filter
        priorityFilter = new ComboBox<>();
        priorityFilter.getItems().addAll("All Priority", "URGENT", "HIGH", "MEDIUM", "LOW");
        priorityFilter.setValue("All Priority");
        priorityFilter.setPrefHeight(40);
        priorityFilter.setStyle("-fx-font-size: 13px;");
        priorityFilter.setOnAction(e -> applyFilters());
        
        Button clearBtn = new Button("Clear Filters");
        clearBtn.setPrefHeight(40);
        clearBtn.setStyle("-fx-background-color: #ecf0f1; " +
                         "-fx-text-fill: #7f8c8d; " +
                         "-fx-font-size: 13px; " +
                         "-fx-background-radius: 8; " +
                         "-fx-cursor: hand;");
        clearBtn.setOnAction(e -> clearFilters());
        
        filterRow.getChildren().addAll(searchField, statusFilter, priorityFilter, clearBtn);
        filterSection.getChildren().addAll(filterTitle, filterRow);
        
        return filterSection;
    }
    
    private void loadTickets() {
        Platform.runLater(() -> {
            ticketsContainer.getChildren().clear();
            
            try {
                List<Ticket> tickets = ticketService.getTicketsByUser(currentUser.getUserId());
                
                if (tickets.isEmpty()) {
                    showEmptyState();
                } else {
                    updateStats(tickets);
                    ticketCountLabel.setText(tickets.size() + " ticket(s) found");
                    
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
                List<Ticket> tickets = ticketService.getTicketsByUser(currentUser.getUserId());
                
                String searchText = searchField.getText().toLowerCase();
                String selectedStatus = statusFilter.getValue();
                String selectedPriority = priorityFilter.getValue();
                
                List<Ticket> filtered = tickets.stream()
                    .filter(t -> searchText.isEmpty() || 
                           t.getTitle().toLowerCase().contains(searchText) ||
                           (t.getDescription() != null && t.getDescription().toLowerCase().contains(searchText)))
                    .filter(t -> "All Status".equals(selectedStatus) ||
                           (t.getStatus() != null && t.getStatus().equalsIgnoreCase(selectedStatus)))
                    .filter(t -> "All Priority".equals(selectedPriority) ||
                           (t.getPriority() != null && t.getPriority().equalsIgnoreCase(selectedPriority)))
                    .collect(Collectors.toList());
                
                if (filtered.isEmpty()) {
                    showEmptyState();
                    ticketCountLabel.setText("No tickets match your filters");
                } else {
                    updateStats(tickets);
                    ticketCountLabel.setText(filtered.size() + " of " + tickets.size() + " ticket(s)");
                    
                    for (Ticket ticket : filtered) {
                        ticketsContainer.getChildren().add(createTicketCard(ticket));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    private void updateStats(List<Ticket> tickets) {
        long open = tickets.stream().filter(t -> "OPEN".equals(t.getStatus())).count();
        long inProgress = tickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
        long resolved = tickets.stream().filter(t -> "RESOLVED".equals(t.getStatus()) || "CLOSED".equals(t.getStatus())).count();
        
        updateStatValue("stat-total", String.valueOf(tickets.size()));
        updateStatValue("stat-open", String.valueOf(open));
        updateStatValue("stat-in-progress", String.valueOf(inProgress));
        updateStatValue("stat-resolved", String.valueOf(resolved));
    }
    
    private void updateStatValue(String id, String value) {
        this.lookupAll(".label").stream()
            .filter(node -> node instanceof Label && id.equals(node.getId()))
            .findFirst()
            .ifPresent(node -> ((Label) node).setText(value));
    }
    
    private VBox createTicketCard(Ticket ticket) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; " +
                     "-fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3);");
        
        // Top row: ID, Priority, Status
        HBox topRow = new HBox(15);
        topRow.setAlignment(Pos.CENTER_LEFT);
        
        Label idLabel = new Label("#" + ticket.getTicketId());
        idLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-font-size: 14px;");
        
        Label priorityBadge = new Label(getPriorityIcon(ticket.getPriority()) + " " + ticket.getPriority());
        priorityBadge.setPadding(new Insets(5, 12, 5, 12));
        priorityBadge.setStyle("-fx-background-color: " + getPriorityColor(ticket.getPriority()) + "20; " +
                              "-fx-text-fill: " + getPriorityColor(ticket.getPriority()) + "; " +
                              "-fx-background-radius: 15; -fx-font-size: 12px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label statusBadge = createStatusBadge(ticket.getStatus());
        
        topRow.getChildren().addAll(idLabel, priorityBadge, spacer, statusBadge);
        
        // Title
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        titleLabel.setWrapText(true);
        
        // Description preview
        String desc = ticket.getDescription();
        if (desc != null && desc.length() > 150) {
            desc = desc.substring(0, 150) + "...";
        }
        Label descLabel = new Label(desc != null ? desc : "No description");
        descLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        descLabel.setWrapText(true);
        
        // Bottom row: Category, Date, Actions
        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_LEFT);
        
        Label categoryLabel = new Label("📁 " + (ticket.getCategory() != null ? ticket.getCategory() : "General"));
        categoryLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 13px;");
        
        Label dateLabel = new Label("📅 " + 
            (ticket.getCreatedAt() != null ? ticket.getCreatedAt().toLocalDate().toString() : "N/A"));
        dateLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 13px;");
        
        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
        
        Button viewBtn = new Button("View Details →");
        viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 20; -fx-background-radius: 8; " +
                        "-fx-cursor: hand;");
        viewBtn.setOnAction(e -> showTicketDetails(ticket));
        
        bottomRow.getChildren().addAll(categoryLabel, dateLabel, bottomSpacer, viewBtn);
        
        card.getChildren().addAll(topRow, titleLabel, descLabel, bottomRow);
        
        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: #f8f9fa; " +
                         "-fx-background-radius: 12; " +
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 5); " +
                         "-fx-cursor: hand;");
        });
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: white; " +
                         "-fx-background-radius: 12; " +
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 3);");
        });
        
        return card;
    }
    
    private Label createStatusBadge(String status) {
        Label badge = new Label(getStatusIcon(status) + " " + status.replace("_", " "));
        badge.setPadding(new Insets(6, 18, 6, 18));
        badge.setStyle("-fx-background-color: " + getStatusColor(status) + "; " +
                      "-fx-text-fill: white; " +
                      "-fx-background-radius: 20; " +
                      "-fx-font-size: 12px; " +
                      "-fx-font-weight: bold;");
        return badge;
    }
    
    private void showTicketDetails(Ticket ticket) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Ticket Details");
        
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().add(ButtonType.CLOSE);
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setPrefWidth(600);
        content.setStyle("-fx-background-color: white;");
        
        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label idLabel = new Label("Ticket #" + ticket.getTicketId());
        idLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        idLabel.setTextFill(Color.web("#2c3e50"));
        
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        
        Label statusBadge = createStatusBadge(ticket.getStatus());
        
        header.getChildren().addAll(idLabel, headerSpacer, statusBadge);
        
        // Title
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        titleLabel.setWrapText(true);
        
        // Info grid
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(20);
        infoGrid.setVgap(12);
        infoGrid.setStyle("-fx-background-color: #f8f9fa; " +
                         "-fx-padding: 15; " +
                         "-fx-background-radius: 8;");
        
        addInfoRow(infoGrid, 0, "Priority", getPriorityIcon(ticket.getPriority()) + " " + ticket.getPriority());
        addInfoRow(infoGrid, 1, "Category", "📁 " + (ticket.getCategory() != null ? ticket.getCategory() : "General"));
        addInfoRow(infoGrid, 2, "Created", "📅 " + (ticket.getCreatedAt() != null ? ticket.getCreatedAt().toString() : "N/A"));
        addInfoRow(infoGrid, 3, "Last Updated", "🕐 " + (ticket.getUpdatedAt() != null ? ticket.getUpdatedAt().toString() : "Never"));
        
        // Description
        Label descTitle = new Label("Description:");
        descTitle.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        
        TextArea descArea = new TextArea(ticket.getDescription());
        descArea.setWrapText(true);
        descArea.setEditable(false);
        descArea.setPrefRowCount(6);
        descArea.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dfe6e9;");
        
        content.getChildren().addAll(header, titleLabel, infoGrid, descTitle, descArea);
        dialogPane.setContent(content);
        
        dialog.showAndWait();
    }
    
    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label lbl = new Label(label + ":");
        lbl.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lbl.setTextFill(Color.web("#7f8c8d"));
        
        Label val = new Label(value);
        val.setFont(Font.font("Segoe UI", 13));
        val.setWrapText(true);
        
        grid.add(lbl, 0, row);
        grid.add(val, 1, row);
    }
    
    private void clearFilters() {
        searchField.clear();
        statusFilter.setValue("All Status");
        priorityFilter.setValue("All Priority");
        loadTickets();
    }
    
    private void showEmptyState() {
        VBox emptyBox = new VBox(20);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(80));
        
        Label emptyIcon = new Label("📭");
        emptyIcon.setFont(Font.font(64));
        
        Label emptyLabel = new Label("No Tickets Found");
        emptyLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        emptyLabel.setTextFill(Color.web("#7f8c8d"));
        
        Label emptySubtext = new Label("You haven't created any support tickets yet");
        emptySubtext.setFont(Font.font("Segoe UI", 14));
        emptySubtext.setTextFill(Color.web("#95a5a6"));
        
        emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptySubtext);
        ticketsContainer.getChildren().add(emptyBox);
        ticketCountLabel.setText("0 tickets");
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
        
        Button retryBtn = new Button("🔄 Retry");
        retryBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                         "-fx-font-size: 14px; -fx-padding: 10 25; -fx-background-radius: 8;");
        retryBtn.setOnAction(e -> loadTickets());
        
        errorBox.getChildren().addAll(errorIcon, errorLabel, retryBtn);
        ticketsContainer.getChildren().add(errorBox);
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
    
    private String getStatusIcon(String status) {
        if (status == null) return "❓";
        return switch (status.toUpperCase()) {
            case "OPEN" -> "🔴";
            case "IN_PROGRESS" -> "🟡";
            case "RESOLVED" -> "✅";
            case "CLOSED" -> "⚫";
            default -> "❓";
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