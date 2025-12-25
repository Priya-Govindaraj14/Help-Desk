package com.helpdesk.ui.user;

import com.helpdesk.model.User;
import com.helpdesk.model.Ticket;
import com.helpdesk.service.TicketService;
import com.helpdesk.ui.DashboardFrame;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class UserDashboard extends DashboardFrame {
    
    private CreateTicketPanel createTicketPanel;
    private ViewTicketsPanel viewTicketsPanel;
    private TicketService ticketService;
    private ScheduledExecutorService scheduler;
    
    private Label totalTicketsLabel;
    private Label openTicketsLabel;
    private Label resolvedTicketsLabel;
    private Label avgResolutionLabel;
    private PieChart statusPieChart;
    private LineChart<Number, Number> trendChart;
    private VBox recentTicketsList;

    public UserDashboard(Stage stage, User currentUser) {
        super(stage, currentUser);
        this.ticketService = new TicketService();
        this.scheduler = Executors.newScheduledThreadPool(1);
    }

    @Override
    protected void addMenuItems(VBox sidebar) {
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea, #764ba2); " +
                        "-fx-padding: 20; -fx-spacing: 15;");
        
        Button dashboardBtn = createModernMenuButton("Dashboard", "📊", true);
        Button createTicketBtn = createModernMenuButton("Create Ticket", "➕", false);
        Button myTicketsBtn = createModernMenuButton("My Tickets", "🎫", false);
        Button profileBtn = createModernMenuButton("Profile", "👤", false);

        dashboardBtn.setOnAction(e -> loadDashboardPanel());
        createTicketBtn.setOnAction(e -> loadCreateTicket());
        myTicketsBtn.setOnAction(e -> loadMyTickets());
        profileBtn.setOnAction(e -> showSuccess("Profile panel coming soon!"));

        sidebar.getChildren().addAll(dashboardBtn, createTicketBtn, myTicketsBtn, profileBtn);
    }

    private Button createModernMenuButton(String text, String icon, boolean isActive) {
        Button btn = new Button(icon + " " + text);
        btn.setStyle("-fx-background-color: " + (isActive ? "#00d4ff" : "rgba(255,255,255,0.1)") + "; " +
                    "-fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 20; " +
                    "-fx-background-radius: 10; -fx-font-weight: bold; -fx-cursor: hand;");
        btn.setPrefWidth(Double.MAX_VALUE);
        
        btn.setOnMouseEntered(e -> {
            if (!isActive) {
                btn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; " +
                            "-fx-font-size: 14px; -fx-padding: 12 20; -fx-background-radius: 10; " +
                            "-fx-font-weight: bold; -fx-cursor: hand;");
            }
        });
        
        btn.setOnMouseExited(e -> {
            if (!isActive) {
                btn.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; " +
                            "-fx-font-size: 14px; -fx-padding: 12 20; -fx-background-radius: 10; " +
                            "-fx-font-weight: bold; -fx-cursor: hand;");
            }
        });
        
        return btn;
    }

    @Override
    protected void loadInitialPanel() {
        loadDashboardPanel();
        startAutoRefresh();
    }

    @Override
    protected String getTitle() {
        return "User Dashboard - Helpdesk System";
    }

    private void loadDashboardPanel() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: linear-gradient(to bottom, #f0f4f8, #e8ecf1); " +
                           "-fx-background-color: linear-gradient(to bottom, #f0f4f8, #e8ecf1);");
        
        VBox dashboard = new VBox(25);
        dashboard.setPadding(new Insets(30));
        dashboard.setStyle("-fx-background-color: transparent;");
        
        HBox header = createDashboardHeader();
        HBox statsCards = createStatisticsCards();
        HBox chartsRow = createChartsRow();
        VBox recentTickets = createRecentTicketsSection();
        
        dashboard.getChildren().addAll(header, statsCards, chartsRow, recentTickets);
        scrollPane.setContent(dashboard);
        
        switchPanel(scrollPane);
        refreshDashboardData();
    }

    private HBox createDashboardHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("Hello, " + currentUser.getFullName());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        titleLabel.setTextFill(Color.web("#667eea"));
        
        Label subtitle = new Label("Track your support requests and get quick resolutions");
        subtitle.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        
        titleBox.getChildren().addAll(titleLabel, subtitle);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        HBox buttonBox = new HBox(12);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button createBtn = createModernActionButton("➕ Create Ticket", "#667eea");
        createBtn.setOnAction(e -> loadCreateTicket());
        
        Button viewBtn = createModernActionButton("📋 View All", "#764ba2");
        viewBtn.setOnAction(e -> loadMyTickets());
        
        buttonBox.getChildren().addAll(createBtn, viewBtn);
        
        header.getChildren().addAll(titleBox, spacer, buttonBox);
        return header;
    }

    private Button createModernActionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                    "-fx-font-size: 13px; -fx-padding: 10 18; -fx-background-radius: 8; " +
                    "-fx-cursor: hand; -fx-font-weight: bold;");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: derive(" + color + ", -15%); -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 18; -fx-background-radius: 8; " +
                        "-fx-cursor: hand; -fx-font-weight: bold;"));
        
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 18; -fx-background-radius: 8; " +
                        "-fx-cursor: hand; -fx-font-weight: bold;"));
        
        return btn;
    }

    private HBox createStatisticsCards() {
        HBox cards = new HBox(20);
        cards.setAlignment(Pos.CENTER);
        HBox.setHgrow(cards, Priority.ALWAYS);
        
        VBox totalCard = createStatCard("Total Tickets", "0", "🎫", "#667eea", "total");
        VBox openCard = createStatCard("Open", "0", "📂", "#f39c12", "open");
        VBox resolvedCard = createStatCard("Resolved", "0", "✅", "#27ae60", "resolved");
        VBox avgCard = createStatCard("Avg Resolution", "0 hrs", "⏱️", "#e74c3c", "average");
        
        cards.getChildren().addAll(totalCard, openCard, resolvedCard, avgCard);
        return cards;
    }

    private VBox createStatCard(String title, String value, String icon, String color, String type) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(25));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 8);");
        card.setPrefWidth(200);
        card.setAlignment(Pos.TOP_LEFT);
        
        addCardHoverEffect(card, color);
        
        Circle iconCircle = new Circle(28);
        iconCircle.setFill(Color.web(color + "15"));
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(28));
        
        StackPane iconStack = new StackPane(iconCircle, iconLabel);
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        valueLabel.setTextFill(Color.web(color));
        
        switch(type) {
            case "total": totalTicketsLabel = valueLabel; break;
            case "open": openTicketsLabel = valueLabel; break;
            case "resolved": resolvedTicketsLabel = valueLabel; break;
            case "average": avgResolutionLabel = valueLabel; break;
        }
        
        VBox content = new VBox(8);
        content.getChildren().addAll(titleLabel, valueLabel);
        
        card.getChildren().addAll(iconStack, content);
        return card;
    }

    private void addCardHoverEffect(VBox card, String color) {
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web(color + "40"));
        shadow.setRadius(20);
        shadow.setSpread(0.1);
        
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
            card.setEffect(shadow);
        });
        
        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            card.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.rgb(0, 0, 0, 0.08), 15, 0, 0, 8));
        });
    }

    private HBox createChartsRow() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.TOP_CENTER);
        
        VBox pieBox = createStatusPieChart();
        VBox lineBox = createTrendChart();
        
        HBox.setHgrow(pieBox, Priority.ALWAYS);
        HBox.setHgrow(lineBox, Priority.ALWAYS);

        row.getChildren().addAll(pieBox, lineBox);
        return row;
    }

    private VBox createStatusPieChart() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(25));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 8);");
        box.setPrefHeight(380);
        
        Label title = new Label("Ticket Status Overview");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#667eea"));
        
        statusPieChart = new PieChart();
        statusPieChart.setLegendVisible(true);
        statusPieChart.setLabelsVisible(true);
        
        VBox.setVgrow(statusPieChart, Priority.ALWAYS);

        box.getChildren().addAll(title, statusPieChart);
        return box;
    }

    private VBox createTrendChart() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(25));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 8);");
        box.setPrefHeight(380);
        
        Label title = new Label("30-Day Ticket Trend");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#667eea"));
        
        NumberAxis xAxis = new NumberAxis(1, 30, 5);
        xAxis.setLabel("Days");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Tickets");

        trendChart = new LineChart<>(xAxis, yAxis);
        trendChart.setLegendVisible(false);
        trendChart.setCreateSymbols(true);

        VBox.setVgrow(trendChart, Priority.ALWAYS);

        box.getChildren().addAll(title, trendChart);
        return box;
    }

    private VBox createRecentTicketsSection() {
        VBox box = new VBox(18);
        box.setPadding(new Insets(25));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 8);");
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("Your Recent Tickets");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#667eea"));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button createBtn = new Button("➕ Create New");
        createBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; " +
                          "-fx-cursor: hand; -fx-font-size: 12px; -fx-padding: 8 16; " +
                          "-fx-background-radius: 8; -fx-font-weight: bold;");
        createBtn.setOnAction(e -> loadCreateTicket());
        
        Button viewAllBtn = new Button("View All →");
        viewAllBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea; " +
                           "-fx-cursor: hand; -fx-font-size: 13px; -fx-font-weight: bold;");
        viewAllBtn.setOnAction(e -> loadMyTickets());
        
        header.getChildren().addAll(title, spacer, createBtn, viewAllBtn);
        
        recentTicketsList = new VBox(12);
        ScrollPane ticketsScroll = new ScrollPane(recentTicketsList);
        ticketsScroll.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent;");
        ticketsScroll.setPrefHeight(300);
        
        box.getChildren().addAll(header, new Separator(), ticketsScroll);
        return box;
    }

    private void refreshRecentTickets() {
        if (recentTicketsList == null) return;
        
        recentTicketsList.getChildren().clear();
        
        try {
            List<Ticket> allTickets = ticketService.getAllTickets();
            List<Ticket> userTickets = allTickets.stream()
                .filter(t -> t.getUserId() == currentUser.getUserId())
                .toList();
            
            if (userTickets.isEmpty()) {
                VBox emptyBox = new VBox(15);
                emptyBox.setAlignment(Pos.CENTER);
                emptyBox.setPadding(new Insets(30));
                
                Label emptyIcon = new Label("📭");
                emptyIcon.setFont(Font.font(48));
                
                Label emptyLabel = new Label("No tickets yet");
                emptyLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
                
                Button createBtn = new Button("➕ Create Your First Ticket");
                createBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; " +
                                  "-fx-font-size: 13px; -fx-padding: 10 20; -fx-background-radius: 8; " +
                                  "-fx-cursor: hand; -fx-font-weight: bold;");
                createBtn.setOnAction(e -> loadCreateTicket());
                
                emptyBox.getChildren().addAll(emptyIcon, emptyLabel, createBtn);
                recentTicketsList.getChildren().add(emptyBox);
            } else {
                int count = 0;
                for (Ticket ticket : userTickets) {
                    if (count >= 5) break;
                    recentTicketsList.getChildren().add(createModernTicketCard(ticket));
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private HBox createModernTicketCard(Ticket ticket) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12;");
        
        Rectangle priorityBar = new Rectangle(4, 60);
        priorityBar.setFill(Color.web(getPriorityColor(ticket.getPriority())));
        priorityBar.setArcWidth(2);
        priorityBar.setArcHeight(2);
        
        VBox info = new VBox(6);
        Label idLabel = new Label("#" + ticket.getTicketId());
        idLabel.setStyle("-fx-text-fill: #667eea; -fx-font-weight: bold; -fx-font-size: 11px;");
        
        Label titleLabel = new Label(ticket.getTitle());
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        titleLabel.setMaxWidth(350);
        titleLabel.setWrapText(true);
        titleLabel.setTextFill(Color.web("#1e3c72"));
        
        String category = ticket.getCategory() != null ? ticket.getCategory() : "General";
        Label detailsLabel = new Label(ticket.getStatus() + " • " + category);
        detailsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        info.getChildren().addAll(idLabel, titleLabel, detailsLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(ticket.getStatus() != null ? ticket.getStatus() : "OPEN");
        statusBadge.setPadding(new Insets(6, 14, 6, 14));
        statusBadge.setStyle("-fx-background-color: " + getStatusBadgeColor(ticket.getStatus()) + "; " +
                            "-fx-text-fill: white; -fx-background-radius: 12; -fx-font-size: 11px; " +
                            "-fx-font-weight: bold;");
        
        card.getChildren().addAll(priorityBar, info, spacer, statusBadge);
        
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #e8ecf1; -fx-background-radius: 12;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12;"));
        
        return card;
    }

    private String getPriorityColor(String priority) {
        if (priority == null) return "#95a5a6";
        return switch (priority.toUpperCase()) {
            case "URGENT" -> "#e74c3c";
            case "HIGH" -> "#f39c12";
            case "MEDIUM" -> "#3498db";
            case "LOW" -> "#27ae60";
            default -> "#95a5a6";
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

    private void refreshDashboardData() {
        Platform.runLater(() -> {
            try {
                List<Ticket> allTickets = ticketService.getAllTickets();
                List<Ticket> userTickets = allTickets.stream()
                    .filter(t -> t.getUserId() == currentUser.getUserId())
                    .toList();
                
                long total = userTickets.size();
                long open = userTickets.stream()
                    .filter(t -> t.getStatus() != null && t.getStatus().equalsIgnoreCase("OPEN"))
                    .count();
                long resolved = userTickets.stream()
                    .filter(t -> t.getStatus() != null && 
                               (t.getStatus().equalsIgnoreCase("RESOLVED") || 
                                t.getStatus().equalsIgnoreCase("CLOSED")))
                    .count();
                
                animateValueChange(totalTicketsLabel, String.valueOf(total));
                animateValueChange(openTicketsLabel, String.valueOf(open));
                animateValueChange(resolvedTicketsLabel, String.valueOf(resolved));
                animateValueChange(avgResolutionLabel, "24 hrs");
                
                updateStatusPieChart(userTickets);
                updateTrendChart();
                refreshRecentTickets();
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void updateStatusPieChart(List<Ticket> userTickets) {
        statusPieChart.getData().clear();
        
        long open = userTickets.stream().filter(t -> "OPEN".equalsIgnoreCase(t.getStatus())).count();
        long inProgress = userTickets.stream()
            .filter(t -> t.getStatus() != null && 
                       (t.getStatus().equalsIgnoreCase("IN_PROGRESS") || 
                        t.getStatus().equalsIgnoreCase("In Progress")))
            .count();
        long resolved = userTickets.stream().filter(t -> "RESOLVED".equalsIgnoreCase(t.getStatus())).count();
        long closed = userTickets.stream().filter(t -> "CLOSED".equalsIgnoreCase(t.getStatus())).count();
        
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
        series.setName("Tickets");
        
        for (int i = 1; i <= 30; i++) {
            series.getData().add(new XYChart.Data<>(i, Math.random() * 10 + 2));
        }
        
        trendChart.getData().add(series);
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

    private void startAutoRefresh() {
        scheduler.scheduleAtFixedRate(() -> {
            Platform.runLater(this::refreshDashboardData);
        }, 30, 30, TimeUnit.SECONDS);
    }

    private void loadCreateTicket() {
        if (createTicketPanel == null) {
            createTicketPanel = new CreateTicketPanel(currentUser);
        }
        switchPanel(createTicketPanel);
    }

    private void loadMyTickets() {
        if (viewTicketsPanel == null) {
            viewTicketsPanel = new ViewTicketsPanel(currentUser);
        }
        switchPanel(viewTicketsPanel);
    }

    public void cleanup() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}