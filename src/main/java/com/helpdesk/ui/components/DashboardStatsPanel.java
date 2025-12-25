package com.helpdesk.ui.components;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.TicketService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.animation.*;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Reusable dashboard statistics component
 * Shows ticket statistics with animated cards
 */
public class DashboardStatsPanel extends VBox {
    
    private User currentUser;
    private TicketService ticketService;
    private GridPane statsGrid;
    private VBox chartArea;
    
    public DashboardStatsPanel(User currentUser) {
        this.currentUser = currentUser;
        this.ticketService = new TicketService();
        initializeUI();
        loadStats();
    }
    
    private void initializeUI() {
        this.setSpacing(25);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");
        
        // Header
        Label headerLabel = new Label("📊 Dashboard Overview");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        headerLabel.setTextFill(Color.web("#2c3e50"));
        
        // Stats Grid
        statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        
        // Chart area for visual representation
        chartArea = new VBox(15);
        chartArea.setPadding(new Insets(20));
        chartArea.setStyle("-fx-background-color: white; " +
                          "-fx-background-radius: 12; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        
        this.getChildren().addAll(headerLabel, statsGrid, chartArea);
    }
    
    private void loadStats() {
        try {
            List<Ticket> tickets = getTicketsForUser();
            
            // Clear existing stats
            statsGrid.getChildren().clear();
            
            // Calculate statistics
            long totalTickets = tickets.size();
            long openTickets = tickets.stream().filter(t -> "OPEN".equals(t.getStatus())).count();
            long inProgressTickets = tickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
            long resolvedTickets = tickets.stream().filter(t -> "RESOLVED".equals(t.getStatus()) || "CLOSED".equals(t.getStatus())).count();
            
            long urgentTickets = tickets.stream().filter(t -> "URGENT".equals(t.getPriority())).count();
            long highTickets = tickets.stream().filter(t -> "HIGH".equals(t.getPriority())).count();
            
            // Add stat cards to grid
            statsGrid.add(createStatCard("📋", String.valueOf(totalTickets), "Total Tickets", "#3498db", "Total tickets in the system"), 0, 0);
            statsGrid.add(createStatCard("🔴", String.valueOf(openTickets), "Open", "#e74c3c", "Tickets waiting to be addressed"), 1, 0);
            statsGrid.add(createStatCard("🟡", String.valueOf(inProgressTickets), "In Progress", "#f39c12", "Tickets being worked on"), 2, 0);
            statsGrid.add(createStatCard("✅", String.valueOf(resolvedTickets), "Resolved", "#27ae60", "Completed tickets"), 3, 0);
            
            statsGrid.add(createStatCard("🔥", String.valueOf(urgentTickets), "Urgent", "#e74c3c", "High priority tickets"), 0, 1);
            statsGrid.add(createStatCard("⚠️", String.valueOf(highTickets), "High Priority", "#e67e22", "Important tickets"), 1, 1);
            
            // Calculate resolution rate
            double resolutionRate = totalTickets > 0 ? (resolvedTickets * 100.0 / totalTickets) : 0;
            statsGrid.add(createStatCard("📈", String.format("%.1f%%", resolutionRate), "Resolution Rate", "#9b59b6", "Percentage of resolved tickets"), 2, 1);
            
            // Average response time (placeholder)
            statsGrid.add(createStatCard("⏱️", "< 2h", "Avg Response", "#16a085", "Average response time"), 3, 1);
            
            // Load chart
            loadChart(tickets);
            
        } catch (Exception e) {
            e.printStackTrace();
            Label errorLabel = new Label("⚠️ Error loading statistics");
            errorLabel.setTextFill(Color.web("#e74c3c"));
            statsGrid.getChildren().add(errorLabel);
        }
    }
    
    private VBox createStatCard(String icon, String value, String label, String color, String tooltip) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(180);
        card.setPrefHeight(130);
        card.setStyle("-fx-background-color: white; " +
                     "-fx-background-radius: 15; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        
        // Icon
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(36));
        
        // Value
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.web(color));
        
        // Label
        Label textLabel = new Label(label);
        textLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
        textLabel.setTextFill(Color.web("#7f8c8d"));
        
        card.getChildren().addAll(iconLabel, valueLabel, textLabel);
        
        // Hover effect with animation
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: " + color + "10; " +
                         "-fx-background-radius: 15; " +
                         "-fx-effect: dropshadow(gaussian, " + color + "60, 15, 0, 0, 5); " +
                         "-fx-cursor: hand;");
            
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: white; " +
                         "-fx-background-radius: 15; " +
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
            
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        
        // Entrance animation
        card.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(500), card);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setDelay(Duration.millis(Math.random() * 300));
        ft.play();
        
        return card;
    }
    
    private void loadChart(List<Ticket> tickets) {
        chartArea.getChildren().clear();
        
        Label chartTitle = new Label("📊 Status Distribution");
        chartTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        chartTitle.setTextFill(Color.web("#2c3e50"));
        
        // Create simple bar chart
        VBox barsContainer = new VBox(15);
        barsContainer.setPadding(new Insets(20, 0, 0, 0));
        
        Map<String, Long> statusCounts = tickets.stream()
            .collect(Collectors.groupingBy(Ticket::getStatus, Collectors.counting()));
        
        String[] statuses = {"OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"};
        String[] colors = {"#e74c3c", "#f39c12", "#27ae60", "#95a5a6"};
        
        long maxCount = statusCounts.values().stream().mapToLong(Long::longValue).max().orElse(1);
        
        for (int i = 0; i < statuses.length; i++) {
            String status = statuses[i];
            long count = statusCounts.getOrDefault(status, 0L);
            
            HBox barRow = new HBox(15);
            barRow.setAlignment(Pos.CENTER_LEFT);
            
            // Label
            Label statusLabel = new Label(status.replace("_", " "));
            statusLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 13));
            statusLabel.setMinWidth(120);
            statusLabel.setTextFill(Color.web("#2c3e50"));
            
            // Bar
            HBox barContainer = new HBox();
            barContainer.setPrefHeight(35);
            barContainer.setMaxWidth(400);
            HBox.setHgrow(barContainer, Priority.ALWAYS);
            
            StackPane bar = new StackPane();
            double barWidth = maxCount > 0 ? (count * 100.0 / maxCount) : 0;
            bar.setPrefWidth(barWidth * 4); // Scale for visibility
            bar.setPrefHeight(35);
            bar.setStyle("-fx-background-color: " + colors[i] + "; " +
                        "-fx-background-radius: 5;");
            
            Label countLabel = new Label(String.valueOf(count));
            countLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            countLabel.setTextFill(Color.WHITE);
            
            bar.getChildren().add(countLabel);
            barContainer.getChildren().add(bar);
            
            barRow.getChildren().addAll(statusLabel, barContainer);
            barsContainer.getChildren().add(barRow);
            
            // Animate bar
            bar.setScaleX(0);
            ScaleTransition st = new ScaleTransition(Duration.millis(800), bar);
            st.setToX(1);
            st.setDelay(Duration.millis(i * 100));
            st.play();
        }
        
        chartArea.getChildren().addAll(chartTitle, barsContainer);
    }
    
    private List<Ticket> getTicketsForUser() {
        String role = currentUser.getRole().toString();
        
        return switch (role) {
            case "ADMIN" -> ticketService.getAllTickets();
            case "AGENT" -> ticketService.getAgentTickets(currentUser.getUserId());
            case "USER" -> ticketService.getTicketsByUser(currentUser.getUserId());
            default -> List.of();
        };
    }
    
    public void refresh() {
        loadStats();
    }
}