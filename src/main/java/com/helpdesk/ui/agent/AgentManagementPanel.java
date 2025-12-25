package com.helpdesk.ui.agent;

import java.util.Map;

import com.helpdesk.model.User;
import com.helpdesk.service.AgentService;

import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class AgentManagementPanel extends VBox {
    @SuppressWarnings("unused")
    private User currentUser;
    private AgentService agentService;
    private TableView<AgentWorkloadDisplay> agentTable;
    private ObservableList<AgentWorkloadDisplay> agentList;
    private TextField searchField;
    private Label totalAgentsLabel;
    private Label avgWorkloadLabel;
    private BarChart<String, Number> workloadChart;

    public AgentManagementPanel(User currentUser) {
        this.currentUser = currentUser;
        this.agentService = new AgentService();
        this.agentList = FXCollections.observableArrayList();
        
        setupUI();
        loadAgents();
    }

    private void setupUI() {
        setPadding(new Insets(30));
        setSpacing(25);
        setStyle("-fx-background-color: #f5f5f5;");

        // Header Section
        HBox header = createHeader();
        
        // Stats Cards Row
        HBox statsRow = createStatsCards();
        
        // Main Content
        VBox mainContent = createMainContent();
        
        getChildren().addAll(header, statsRow, mainContent);
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(5);
        Label title = new Label("Agent Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#2c3e50"));
        
        Label subtitle = new Label("Monitor and manage agent performance");
        subtitle.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
        
        titleBox.getChildren().addAll(title, subtitle);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        
        Button refreshBtn = createStyledButton("🔄 Refresh", "#3498db");
        refreshBtn.setOnAction(e -> loadAgents());
        
        header.getChildren().addAll(titleBox, spacer, refreshBtn);
        return header;
    }

    private HBox createStatsCards() {
        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER);
        
        VBox totalCard = createStatCard("Total Agents", "0", "👨‍💼", "#3498db");
        totalAgentsLabel = (Label) ((VBox) ((HBox) totalCard.getChildren().get(0)).getChildren().get(1)).getChildren().get(1);
        
        VBox avgCard = createStatCard("Avg Workload", "0", "📊", "#9b59b6");
        avgWorkloadLabel = (Label) ((VBox) ((HBox) avgCard.getChildren().get(0)).getChildren().get(1)).getChildren().get(1);
        
        VBox activeCard = createStatCard("Active Agents", "0", "✅", "#27ae60");
        
        statsRow.getChildren().addAll(totalCard, avgCard, activeCard);
        return statsRow;
    }

    private VBox createStatCard(String title, String value, String icon, String color) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 4);");
        card.setPrefWidth(250);
        card.setPrefHeight(120);
        card.setAlignment(Pos.CENTER_LEFT);
        
        // Icon and content
        Circle iconCircle = new Circle(22);
        iconCircle.setFill(Color.web(color + "30"));
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(22));
        
        StackPane iconStack = new StackPane(iconCircle, iconLabel);
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(color));
        
        VBox textBox = new VBox(5, titleLabel, valueLabel);
        HBox layout = new HBox(15, iconStack, textBox);
        layout.setAlignment(Pos.CENTER_LEFT);
        
        card.getChildren().add(layout);
        
        return card;
    }

    private VBox createMainContent() {
        VBox content = new VBox(20);
        
        // Search and Filter Bar
        HBox searchBar = createSearchBar();
        
        // Split view: Table and Chart
        HBox splitView = new HBox(20);
        
        // Table Section
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);

        VBox tableSection = createTableSection();
        HBox.setHgrow(searchBox, javafx.scene.layout.Priority.ALWAYS);

        // Chart Section
        VBox chartSection = createChartSection();
        chartSection.setPrefWidth(400);
        
        splitView.getChildren().addAll(tableSection, chartSection);
        
        content.getChildren().addAll(searchBar, splitView);
        return content;
    }

    private HBox createSearchBar() {
        HBox searchBar = new HBox(15);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(15));
        searchBar.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 3);");
        
        Label searchIcon = new Label("🔍");
        searchIcon.setFont(Font.font(16));
        
        searchField = new TextField();
        searchField.setPromptText("Search agents by name...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; " +
                            "-fx-font-size: 14px;");
        searchField.textProperty().addListener((obs, old, newVal) -> filterAgents(newVal));
        HBox centerBox = new HBox();
        centerBox.setSpacing(10);

        Region spacer = new Region();
        HBox.setHgrow(centerBox, javafx.scene.layout.Priority.ALWAYS);

        
        Button viewDetailsBtn = createStyledButton("👁️ View Details", "#27ae60");
        viewDetailsBtn.setOnAction(e -> viewAgentDetails());
        
        Button exportBtn = createStyledButton("📥 Export", "#95a5a6");
        exportBtn.setOnAction(e -> showInfo("Export feature coming soon!"));
        
        searchBar.getChildren().addAll(searchIcon, searchField, spacer, viewDetailsBtn, exportBtn);
        return searchBar;
    }

    private VBox createTableSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 4);");
        
        Label tableTitle = new Label("Agent Workload Overview");
        tableTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        tableTitle.setTextFill(Color.web("#2c3e50"));
        
        agentTable = new TableView<>();
        setupTable();
        agentTable.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(agentTable, javafx.scene.layout.Priority.ALWAYS);

        section.getChildren().addAll(tableTitle, agentTable);
        return section;
    }

    private VBox createChartSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 4);");
        
        Label chartTitle = new Label("Workload Distribution");
        chartTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        chartTitle.setTextFill(Color.web("#2c3e50"));
        
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Tickets");
        
        workloadChart = new BarChart<>(xAxis, yAxis);
        workloadChart.setLegendVisible(true);
        workloadChart.setTitle("");
        workloadChart.setPrefHeight(400);
        
        VBox.setVgrow(workloadChart, javafx.scene.layout.Priority.ALWAYS);
        section.getChildren().addAll(chartTitle, workloadChart);
        return section;
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        // Name Column with custom styling
        TableColumn<AgentWorkloadDisplay, String> nameCol = new TableColumn<>("Agent Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("agentName"));
        nameCol.setPrefWidth(180);
        nameCol.setCellFactory(col -> new TableCell<AgentWorkloadDisplay, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cell = new HBox(10);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    
                    Circle avatar = new Circle(15);
                    avatar.setFill(Color.web("#3498db30"));
                    Label initials = new Label(item.substring(0, Math.min(2, item.length())).toUpperCase());
                    initials.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold; -fx-font-size: 11px;");
                    StackPane avatarStack = new StackPane(avatar, initials);
                    
                    Label nameLabel = new Label(item);
                    nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                    
                    cell.getChildren().addAll(avatarStack, nameLabel);
                    setGraphic(cell);
                    setText(null);
                }
            }
        });

        TableColumn<AgentWorkloadDisplay, Integer> assignedCol = new TableColumn<>("Assigned");
        assignedCol.setCellValueFactory(new PropertyValueFactory<>("assignedTickets"));
        assignedCol.setPrefWidth(90);
        styleNumberColumn(assignedCol, "#3498db");

        TableColumn<AgentWorkloadDisplay, Integer> openCol = new TableColumn<>("Open");
        openCol.setCellValueFactory(new PropertyValueFactory<>("openTickets"));
        openCol.setPrefWidth(80);
        styleNumberColumn(openCol, "#e74c3c");

        TableColumn<AgentWorkloadDisplay, Integer> inProgressCol = new TableColumn<>("In Progress");
        inProgressCol.setCellValueFactory(new PropertyValueFactory<>("inProgressTickets"));
        inProgressCol.setPrefWidth(100);
        styleNumberColumn(inProgressCol, "#f39c12");

        TableColumn<AgentWorkloadDisplay, Integer> resolvedCol = new TableColumn<>("Resolved");
        resolvedCol.setCellValueFactory(new PropertyValueFactory<>("resolvedTickets"));
        resolvedCol.setPrefWidth(90);
        styleNumberColumn(resolvedCol, "#27ae60");

        // Performance Column
        TableColumn<AgentWorkloadDisplay, Integer> performanceCol = new TableColumn<>("Performance");
        performanceCol.setCellValueFactory(new PropertyValueFactory<>("assignedTickets"));
        performanceCol.setPrefWidth(120);
        performanceCol.setCellFactory(col -> new TableCell<AgentWorkloadDisplay, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    AgentWorkloadDisplay agent = getTableView().getItems().get(getIndex());
                    double performance = agent.getResolvedTickets() / (double) Math.max(agent.getAssignedTickets(), 1) * 100;
                    
                    VBox perfBox = new VBox(3);
                    perfBox.setAlignment(Pos.CENTER_LEFT);
                    
                    Label perfLabel = new Label(String.format("%.0f%%", performance));
                    perfLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
                    
                    javafx.scene.control.ProgressBar progressBar = new javafx.scene.control.ProgressBar(performance / 100);
                    progressBar.setPrefWidth(100);
                    progressBar.setPrefHeight(6);
                    progressBar.setStyle("-fx-accent: " + getPerformanceColor(performance) + ";");
                    
                    perfBox.getChildren().addAll(perfLabel, progressBar);
                    setGraphic(perfBox);
                }
            }
        });

        agentTable.getColumns().addAll(nameCol, assignedCol, openCol, inProgressCol, resolvedCol, performanceCol);
        agentTable.setItems(agentList);
        agentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
}

    private void styleNumberColumn(TableColumn<AgentWorkloadDisplay, Integer> column, String color) {
        column.setCellFactory(col -> new TableCell<AgentWorkloadDisplay, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-alignment: CENTER;");
                }
            }
        });
        column.setStyle("-fx-alignment: CENTER;");
    }

    private String getPerformanceColor(double performance) {
        if (performance >= 75) return "#27ae60";
        if (performance >= 50) return "#f39c12";
        return "#e74c3c";
    }

    private void loadAgents() {
        try {
            agentList.clear();
            Map<User, AgentService.AgentWorkload> workloads = agentService.getAllAgentWorkloads();
            
            int totalWorkload = 0;
            for (Map.Entry<User, AgentService.AgentWorkload> entry : workloads.entrySet()) {
                AgentService.AgentWorkload workload = entry.getValue();
                agentList.add(new AgentWorkloadDisplay(
                    workload.agentName,
                    workload.assignedTickets,
                    workload.openTickets,
                    workload.inProgressTickets,
                    workload.resolvedTickets
                ));
                totalWorkload += workload.assignedTickets;
            }
            
            // Update stats
            updateStats(workloads.size(), totalWorkload);
            
            // Update chart
            updateChart();
            
            // Fade in animation
            FadeTransition fade = new FadeTransition(Duration.millis(300), agentTable);
            fade.setFromValue(0.5);
            fade.setToValue(1.0);
            fade.play();
            
        } catch (Exception e) {
            showError("Error loading agents: " + e.getMessage());
        }
    }

    private void updateStats(int totalAgents, int totalWorkload) {
        totalAgentsLabel.setText(String.valueOf(totalAgents));
        
        if (totalAgents > 0) {
            double avgWorkload = totalWorkload / (double) totalAgents;
            avgWorkloadLabel.setText(String.format("%.1f", avgWorkload));
        } else {
            avgWorkloadLabel.setText("0");
        }
    }

    private void updateChart() {
        workloadChart.getData().clear();
        
        if (agentList.isEmpty()) return;
        
        XYChart.Series<String, Number> openSeries = new XYChart.Series<>();
        openSeries.setName("Open");
        
        XYChart.Series<String, Number> inProgressSeries = new XYChart.Series<>();
        inProgressSeries.setName("In Progress");
        
        XYChart.Series<String, Number> resolvedSeries = new XYChart.Series<>();
        resolvedSeries.setName("Resolved");
        
        for (AgentWorkloadDisplay agent : agentList) {
            String shortName = agent.getAgentName().split(" ")[0]; // First name only
            openSeries.getData().add(new XYChart.Data<>(shortName, agent.getOpenTickets()));
            inProgressSeries.getData().add(new XYChart.Data<>(shortName, agent.getInProgressTickets()));
            resolvedSeries.getData().add(new XYChart.Data<>(shortName, agent.getResolvedTickets()));
        }
        
        // FIXED: No type safety warning
        workloadChart.getData().addAll(
            java.util.List.of(openSeries, inProgressSeries, resolvedSeries)
        );
    }


    private void filterAgents(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            agentTable.setItems(agentList);
        } else {
            ObservableList<AgentWorkloadDisplay> filtered = agentList.filtered(
                agent -> agent.getAgentName().toLowerCase().contains(searchText.toLowerCase())
            );
            agentTable.setItems(filtered);
        }
    }

    private void viewAgentDetails() {
        AgentWorkloadDisplay selected = agentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select an agent first!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Agent Performance Details");
        alert.setHeaderText("Agent: " + selected.getAgentName());
        
        double performance = selected.getResolvedTickets() / (double) Math.max(selected.getAssignedTickets(), 1) * 100;
        
        alert.setContentText(
            "📊 Performance Metrics\n\n" +
            "Total Assigned: " + selected.getAssignedTickets() + " tickets\n" +
            "Open: " + selected.getOpenTickets() + " tickets\n" +
            "In Progress: " + selected.getInProgressTickets() + " tickets\n" +
            "Resolved: " + selected.getResolvedTickets() + " tickets\n\n" +
            "Resolution Rate: " + String.format("%.1f%%", performance) + "\n" +
            "Status: " + (performance >= 75 ? "Excellent ⭐" : performance >= 50 ? "Good 👍" : "Needs Improvement 📈")
        );
        alert.showAndWait();
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                    "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 6; " +
                    "-fx-cursor: hand; -fx-font-weight: bold;");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: derive(" + color + ", -10%); -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 6; " +
                        "-fx-cursor: hand; -fx-font-weight: bold;"));
        
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 8 16; -fx-background-radius: 6; " +
                        "-fx-cursor: hand; -fx-font-weight: bold;"));
        
        return btn;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Operation Failed");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner class for display in table
    public static class AgentWorkloadDisplay {
        private String agentName;
        private int assignedTickets;
        private int openTickets;
        private int inProgressTickets;
        private int resolvedTickets;

        public AgentWorkloadDisplay(String agentName, int assignedTickets, 
                                   int openTickets, int inProgressTickets, int resolvedTickets) {
            this.agentName = agentName;
            this.assignedTickets = assignedTickets;
            this.openTickets = openTickets;
            this.inProgressTickets = inProgressTickets;
            this.resolvedTickets = resolvedTickets;
        }

        public String getAgentName() { return agentName; }
        public int getAssignedTickets() { return assignedTickets; }
        public int getOpenTickets() { return openTickets; }
        public int getInProgressTickets() { return inProgressTickets; }
        public int getResolvedTickets() { return resolvedTickets; }
    }
}