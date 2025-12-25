package com.helpdesk.ui.agent;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.TicketService;
import com.helpdesk.ui.DashboardFrame;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AgentDashboard extends DashboardFrame {
    
    private AssignedTicketsPanel assignedTicketsPanel;
    private AvailableTicketsPanel availableTicketsPanel;
    private TicketService ticketService;
    private ScheduledExecutorService scheduler;
    
    // Dashboard components for updates
    private Label assignedCountLabel;
    private Label openCountLabel;
    private Label resolvedTodayLabel;
    private Label availableCountLabel; // NEW: Shows unassigned tickets count
    private ProgressBar weeklyGoalProgress;
    private Label progressLabel;
    private PieChart statusPieChart;
    private LineChart<Number, Number> trendChart;
    
    // Reference for ticket list updates
    private VBox ticketsList;

    public AgentDashboard(Stage stage, User currentUser) {
        super(stage, currentUser);
        this.ticketService = new TicketService();
        this.scheduler = Executors.newScheduledThreadPool(1);
    }

    @Override
    protected void addMenuItems(VBox sidebar) {
        Button dashboardBtn = createMenuButton("Dashboard", "📊");
        Button myTicketsBtn = createMenuButton("My Tickets", "🎫");
        Button allTicketsBtn = createMenuButton("Available Tickets", "📋");
        Button profileBtn = createMenuButton("Profile", "👤");
        Button helpBtn = createMenuButton("Help", "❓");

        dashboardBtn.setOnAction(e -> loadDashboardPanel());
        myTicketsBtn.setOnAction(e -> loadMyTickets());
        allTicketsBtn.setOnAction(e -> loadAvailableTickets());
        profileBtn.setOnAction(e -> showSuccess("Profile panel coming soon!"));
        helpBtn.setOnAction(e -> showSuccess("Help documentation coming soon!"));

        sidebar.getChildren().addAll(dashboardBtn, myTicketsBtn, allTicketsBtn, profileBtn, helpBtn);
    }

    @Override
    protected void loadInitialPanel() {
        loadDashboardPanel();
        startAutoRefresh();
    }

    @Override
    protected String getTitle() {
        return "Agent Dashboard - Helpdesk System";
    }

    private void loadDashboardPanel() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f5f5; -fx-background-color: #f5f5f5;");
        
        VBox dashboard = new VBox(25);
        dashboard.setPadding(new Insets(30));
        dashboard.setStyle("-fx-background-color: #f5f5f5;");
        
        HBox header = createDashboardHeader();
        HBox performanceCards = createPerformanceCards();
        HBox chartsRow = createChartsRow();
        VBox weeklyGoal = createWeeklyGoalSection();
        VBox recentTickets = createRecentTicketsSection();
        
        dashboard.getChildren().addAll(header, performanceCards, chartsRow, weeklyGoal, recentTickets);
        scrollPane.setContent(dashboard);
        
        switchPanel(scrollPane);
        refreshDashboardData();
    }

    private HBox createDashboardHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("Agent Dashboard");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        
        Label welcomeLabel = new Label("Welcome back, " + currentUser.getFullName() + "!");
        welcomeLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 16px;");
        
        titleBox.getChildren().addAll(titleLabel, welcomeLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        
        Button refreshBtn = createStyledButton("🔄 Refresh", "#3498db");
        refreshBtn.setOnAction(e -> refreshDashboardData());
        
        Button viewAllBtn = createStyledButton("📋 My Tickets", "#27ae60");
        viewAllBtn.setOnAction(e -> loadMyTickets());
        
        header.getChildren().addAll(titleBox, spacer, refreshBtn, viewAllBtn);
        return header;
    }

    private HBox createPerformanceCards() {
        HBox cards = new HBox(20);
        cards.setAlignment(Pos.CENTER);
        
        VBox assignedCard = createPerformanceCard("My Tickets", "0", "🎫", "#3498db", "assigned");
        VBox availableCard = createPerformanceCard("Available", "0", "📥", "#9b59b6", "available");
        VBox openCard = createPerformanceCard("In Progress", "0", "📂", "#e74c3c", "open");
        VBox resolvedCard = createPerformanceCard("Resolved", "0", "✅", "#27ae60", "resolved");
        
        cards.getChildren().addAll(assignedCard, availableCard, openCard, resolvedCard);
        return cards;
    }

    private VBox createPerformanceCard(String title, String value, String icon, String color, String type) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        card.setPrefWidth(220);
        card.setPrefHeight(150);
        card.setAlignment(Pos.CENTER_LEFT);
        
        addHoverEffect(card);
        
        Circle iconCircle = new Circle(25);
        iconCircle.setFill(Color.web(color + "30"));
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(24));
        
        StackPane iconStack = new StackPane(iconCircle, iconLabel);
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px; -fx-font-weight: normal;");
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.web(color));
        
        switch(type) {
            case "assigned": assignedCountLabel = valueLabel; break;
            case "available": availableCountLabel = valueLabel; break;
            case "open": openCountLabel = valueLabel; break;
            case "resolved": resolvedTodayLabel = valueLabel; break;
        }
        
        VBox content = new VBox(8, titleLabel, valueLabel);
        HBox layout = new HBox(15, iconStack, content);
        layout.setAlignment(Pos.CENTER_LEFT);
        
        card.getChildren().add(layout);
        
        // Make available card clickable
        if ("available".equals(type)) {
            card.setOnMouseClicked(e -> loadAvailableTickets());
        }
        
        return card;
    }

    private HBox createChartsRow() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);
        
        VBox pieBox = createStatusPieChart();
        VBox lineBox = createTrendLineChart();
        
        HBox.setHgrow(pieBox, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(lineBox, javafx.scene.layout.Priority.ALWAYS);

        row.getChildren().addAll(pieBox, lineBox);
        return row;
    }

    private VBox createStatusPieChart() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        box.setPrefHeight(350);
        
        Label title = new Label("My Tickets Status");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#2c3e50"));
        
        statusPieChart = new PieChart();
        statusPieChart.setLegendVisible(true);
        statusPieChart.setLabelsVisible(true);
        
        VBox.setVgrow(statusPieChart, javafx.scene.layout.Priority.ALWAYS);

        box.getChildren().addAll(title, statusPieChart);
        return box;
    }

    private VBox createTrendLineChart() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        box.setPrefHeight(350);
        
        Label title = new Label("7-Day Resolution Trend");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#2c3e50"));
        
        NumberAxis xAxis = new NumberAxis(1, 7, 1);
        xAxis.setLabel("Day");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Resolved Tickets");

        trendChart = new LineChart<>(xAxis, yAxis);
        trendChart.setLegendVisible(false);
        trendChart.setCreateSymbols(true);

        VBox.setVgrow(trendChart, javafx.scene.layout.Priority.ALWAYS);

        box.getChildren().addAll(title, trendChart);
        return box;
    }

    private VBox createWeeklyGoalSection() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label trophy = new Label("🏆");
        trophy.setFont(Font.font(32));
        
        VBox textBox = new VBox(5);
        Label title = new Label("Weekly Resolution Goal");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("Keep up the great work!");
        subtitle.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        
        textBox.getChildren().addAll(title, subtitle);
        header.getChildren().addAll(trophy, textBox);
        
        weeklyGoalProgress = new ProgressBar(0);
        weeklyGoalProgress.setPrefWidth(Double.MAX_VALUE);
        weeklyGoalProgress.setPrefHeight(30);
        weeklyGoalProgress.setStyle("-fx-accent: #27ae60;");
        
        progressLabel = new Label("0% Complete (0/20 tickets)");
        progressLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        
        box.getChildren().addAll(header, weeklyGoalProgress, progressLabel);
        return box;
    }

    private VBox createRecentTicketsSection() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("My Recent Tickets");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#2c3e50"));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        
        Button viewAllBtn = new Button("View All →");
        viewAllBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; " +
                           "-fx-cursor: hand; -fx-font-size: 14px;");
        viewAllBtn.setOnAction(e -> loadMyTickets());
        
        Button pickUpBtn = new Button("📥 Pick Up Tickets");
        pickUpBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; " +
                          "-fx-cursor: hand; -fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 5;");
        pickUpBtn.setOnAction(e -> loadAvailableTickets());
        
        header.getChildren().addAll(title, spacer, pickUpBtn, viewAllBtn);
        
        ticketsList = new VBox(10);
        
        box.getChildren().addAll(header, ticketsList);
        return box;
    }

    private void refreshRecentTickets() {
        if (ticketsList == null) return;
        
        ticketsList.getChildren().clear();
        
        try {
            List<Ticket> myTickets = ticketService.getAgentTickets(currentUser.getUserId());
            
            if (myTickets.isEmpty()) {
                VBox emptyBox = new VBox(10);
                emptyBox.setAlignment(Pos.CENTER);
                emptyBox.setPadding(new Insets(20));
                
                Label emptyLabel = new Label("No tickets assigned yet");
                emptyLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
                
                Button pickUpBtn = new Button("📥 Pick Up Available Tickets");
                pickUpBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; " +
                                  "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
                pickUpBtn.setOnAction(e -> loadAvailableTickets());
                
                emptyBox.getChildren().addAll(emptyLabel, pickUpBtn);
                ticketsList.getChildren().add(emptyBox);
            } else {
                int count = 0;
                for (Ticket ticket : myTickets) {
                    if (count >= 5) break;
                    ticketsList.getChildren().add(createTicketCard(ticket));
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Label errorLabel = new Label("Error loading tickets");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");
            ticketsList.getChildren().add(errorLabel);
        }
    }

    private HBox createTicketCard(Ticket ticket) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;");
        
        VBox priorityBox = new VBox(5);
        priorityBox.setAlignment(Pos.CENTER);
        priorityBox.setPrefWidth(60);
        
        Label priorityIcon = new Label(getPriorityIcon(ticket.getPriority()));
        priorityIcon.setFont(Font.font(20));
        
        Label priorityLabel = new Label(ticket.getPriority() != null ? ticket.getPriority() : "N/A");
        priorityLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");
        
        priorityBox.getChildren().addAll(priorityIcon, priorityLabel);
        
        VBox info = new VBox(5);
        Label idLabel = new Label("#" + ticket.getTicketId());
        idLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-font-size: 12px;");
        
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        titleLabel.setMaxWidth(400);
        titleLabel.setWrapText(true);
        
        String category = ticket.getCategory() != null ? ticket.getCategory() : "General";
        Label detailsLabel = new Label(ticket.getStatus() + " • " + category);
        detailsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

        info.getChildren().addAll(idLabel, titleLabel, detailsLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label statusBadge = new Label(ticket.getStatus() != null ? ticket.getStatus() : "OPEN");
        statusBadge.setPadding(new Insets(5, 15, 5, 15));
        statusBadge.setStyle("-fx-background-color: " + getStatusBadgeColor(ticket.getStatus()) + "; " +
                            "-fx-text-fill: white; -fx-background-radius: 12; -fx-font-size: 11px;");
        
        card.getChildren().addAll(priorityBox, info, spacer, statusBadge);
        
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #e8eaf0; -fx-background-radius: 10; -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10;"));
        
        return card;
    }

    private void refreshDashboardData() {
        Platform.runLater(() -> {
            try {
                // DEBUG: Log all tickets
                List<Ticket> allTickets = ticketService.getAllTickets();
                System.out.println("DEBUG: Total tickets in system: " + allTickets.size());
                for (Ticket t : allTickets) {
                    System.out.println("  -> Ticket #" + t.getTicketId() + 
                        " | Status: " + t.getStatus() + 
                        " | AgentId: " + t.getAgentId() +
                        " | Title: " + t.getTitle());
                }
                
                // Get tickets assigned to this agent
                List<Ticket> myTickets = ticketService.getAgentTickets(currentUser.getUserId());
                System.out.println("DEBUG: Tickets assigned to agent " + currentUser.getUserId() + ": " + myTickets.size());
                
                // Get unassigned tickets
                List<Ticket> unassignedTickets = ticketService.getUnassignedTickets();
                System.out.println("DEBUG: Unassigned tickets available: " + unassignedTickets.size());
                
                long inProgressCount = myTickets.stream()
                    .filter(t -> "IN_PROGRESS".equalsIgnoreCase(t.getStatus()) || 
                                "In Progress".equalsIgnoreCase(t.getStatus()) ||
                                "OPEN".equalsIgnoreCase(t.getStatus()))
                    .count();
                long resolvedCount = myTickets.stream()
                    .filter(t -> "RESOLVED".equalsIgnoreCase(t.getStatus()) || 
                                "CLOSED".equalsIgnoreCase(t.getStatus()))
                    .count();
                
                animateValueChange(assignedCountLabel, String.valueOf(myTickets.size()));
                animateValueChange(availableCountLabel, String.valueOf(unassignedTickets.size()));
                animateValueChange(openCountLabel, String.valueOf(inProgressCount));
                animateValueChange(resolvedTodayLabel, String.valueOf(resolvedCount));
                
                updateStatusPieChart(myTickets);
                updateTrendChart();
                updateWeeklyGoal(resolvedCount);
                refreshRecentTickets();
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void updateStatusPieChart(List<Ticket> myTickets) {
        statusPieChart.getData().clear();
        
        long open = myTickets.stream().filter(t -> "OPEN".equalsIgnoreCase(t.getStatus())).count();
        long inProgress = myTickets.stream()
            .filter(t -> "IN_PROGRESS".equalsIgnoreCase(t.getStatus()) || "In Progress".equalsIgnoreCase(t.getStatus()))
            .count();
        long resolved = myTickets.stream().filter(t -> "RESOLVED".equalsIgnoreCase(t.getStatus())).count();
        long closed = myTickets.stream().filter(t -> "CLOSED".equalsIgnoreCase(t.getStatus())).count();
        
        if (open > 0) statusPieChart.getData().add(new PieChart.Data("Open (" + open + ")", open));
        if (inProgress > 0) statusPieChart.getData().add(new PieChart.Data("In Progress (" + inProgress + ")", inProgress));
        if (resolved > 0) statusPieChart.getData().add(new PieChart.Data("Resolved (" + resolved + ")", resolved));
        if (closed > 0) statusPieChart.getData().add(new PieChart.Data("Closed (" + closed + ")", closed));
        
        if (statusPieChart.getData().isEmpty()) {
            statusPieChart.getData().add(new PieChart.Data("No tickets", 1));
        }
        
        Platform.runLater(() -> {
            String[] colors = {"#e74c3c", "#f39c12", "#27ae60", "#95a5a6"};
            int i = 0;
            for (PieChart.Data data : statusPieChart.getData()) {
                if (data.getNode() != null) {
                    data.getNode().setStyle("-fx-pie-color: " + colors[i % colors.length] + ";");
                }
                i++;
            }
        });
    }

    private void updateTrendChart() {
        trendChart.getData().clear();
        
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Resolved");
        
        series.getData().add(new XYChart.Data<>(1, 3));
        series.getData().add(new XYChart.Data<>(2, 5));
        series.getData().add(new XYChart.Data<>(3, 4));
        series.getData().add(new XYChart.Data<>(4, 7));
        series.getData().add(new XYChart.Data<>(5, 6));
        series.getData().add(new XYChart.Data<>(6, 8));
        series.getData().add(new XYChart.Data<>(7, 5));
        
        trendChart.getData().add(series);
    }

    private void updateWeeklyGoal(long resolved) {
        double goal = 20.0;
        double progress = Math.min(resolved / goal, 1.0);
        weeklyGoalProgress.setProgress(progress);
        
        int percentage = (int)(progress * 100);
        if (progressLabel != null) {
            progressLabel.setText(percentage + "% Complete (" + resolved + "/20 tickets)");
        }
    }

    private void animateValueChange(Label label, String newValue) {
        if (label == null) return;
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), label);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.3);
        
        fadeOut.setOnFinished(e -> {
            label.setText(newValue);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(150), label);
            fadeIn.setFromValue(0.3);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        
        fadeOut.play();
    }

    private void addHoverEffect(VBox card) {
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.2));
        shadow.setRadius(15);
        
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.03);
            st.setToY(1.03);
            st.play();
            card.setEffect(shadow);
        });
        
        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            card.setEffect(null);
        });
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                    "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; " +
                    "-fx-cursor: hand;");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: derive(" + color + ", -10%); -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; " +
                        "-fx-cursor: hand;"));
        
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; " +
                        "-fx-cursor: hand;"));
        
        return btn;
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

    private String getStatusBadgeColor(String status) {
        if (status == null) return "#3498db";
        return switch (status.toUpperCase()) {
            case "OPEN" -> "#e74c3c";
            case "IN_PROGRESS", "IN PROGRESS" -> "#f39c12";
            case "RESOLVED" -> "#27ae60";
            case "CLOSED" -> "#95a5a6";
            default -> "#3498db";
        };
    }

    private void startAutoRefresh() {
        scheduler.scheduleAtFixedRate(() -> {
            Platform.runLater(this::refreshDashboardData);
        }, 30, 30, TimeUnit.SECONDS);
    }
    
    public void refresh() {
        refreshDashboardData();
    }
    
    private void loadMyTickets() {
        if (assignedTicketsPanel == null) {
            assignedTicketsPanel = new AssignedTicketsPanel(currentUser);
        } else {
            assignedTicketsPanel.refresh();
        }
        switchPanel(assignedTicketsPanel);
    }

    private void loadAvailableTickets() {
        if (availableTicketsPanel == null) {
            availableTicketsPanel = new AvailableTicketsPanel(currentUser);
            availableTicketsPanel.setOnTicketAssigned(() -> {
                if (assignedTicketsPanel != null) {
                    assignedTicketsPanel.refresh();
                }
                refreshDashboardData();
            });
        } else {
            availableTicketsPanel.refresh();
        }
        switchPanel(availableTicketsPanel);
    }
    
    public void cleanup() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}