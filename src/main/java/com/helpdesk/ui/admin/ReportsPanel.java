package com.helpdesk.ui.admin;

import com.helpdesk.model.User;
import com.helpdesk.service.ReportService;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class ReportsPanel extends VBox {
    
    private User currentUser;
    private ReportService reportService;
    private TextArea reportArea;
    private Label reportTitleLabel;
    private Button exportBtn;
    private ProgressIndicator progressIndicator;

    public ReportsPanel(User currentUser) {
        this.currentUser = currentUser;
        this.reportService = new ReportService();
        setupUI();
    }

    private void setupUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f5f5;");

        // Header Section
        HBox header = createHeader();
        
        // Report Selection Cards
        GridPane reportCards = createReportCards();
        
        // Report Display Section
        VBox reportDisplaySection = createReportDisplaySection();
        
        VBox.setVgrow(reportDisplaySection, Priority.ALWAYS);
        
        this.getChildren().addAll(header, reportCards, reportDisplaySection);
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("📊 Reports & Analytics");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        Label subtitleLabel = new Label("Generate comprehensive system reports");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        exportBtn = new Button("📥 Export Report");
        exportBtn.setStyle(
            "-fx-background-color: #27ae60; -fx-text-fill: white; " +
            "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;"
        );
        exportBtn.setDisable(true);
        exportBtn.setOnAction(e -> exportReport());

        header.getChildren().addAll(titleBox, spacer, exportBtn);
        return header;
    }

    private GridPane createReportCards() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);

        // Report Card 1: Ticket Summary
        VBox card1 = createReportCard(
            "📋 Ticket Summary",
            "Overview of all tickets by status",
            "#3498db",
            () -> generateTicketSummary()
        );

        // Report Card 2: Priority Distribution
        VBox card2 = createReportCard(
            "🎯 Priority Report",
            "Tickets breakdown by priority level",
            "#e74c3c",
            () -> generatePriorityReport()
        );

        // Report Card 3: User Activity
        VBox card3 = createReportCard(
            "👥 User Activity",
            "User engagement and ticket creation",
            "#f39c12",
            () -> generateUserActivity()
        );

        // Report Card 4: Agent Performance
        VBox card4 = createReportCard(
            "⭐ Agent Performance",
            "Agent workload and resolution stats",
            "#9b59b6",
            () -> generateAgentPerformance()
        );

        // Report Card 5: Comprehensive Report
        VBox card5 = createReportCard(
            "📊 Comprehensive",
            "Complete system report with all metrics",
            "#16a085",
            () -> generateComprehensive()
        );

        grid.add(card1, 0, 0);
        grid.add(card2, 1, 0);
        grid.add(card3, 2, 0);
        grid.add(card4, 0, 1);
        grid.add(card5, 1, 1);

        return grid;
    }

    private VBox createReportCard(String title, String description, String color, Runnable action) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(250);
        card.setPrefHeight(150);
        card.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5); " +
            "-fx-cursor: hand;"
        );

        // Icon Circle
        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(60, 60);
        iconCircle.setStyle(
            "-fx-background-color: " + color + "20; " +
            "-fx-background-radius: 30;"
        );
        
        Label iconLabel = new Label(title.substring(0, 2)); // Extract emoji
        iconLabel.setFont(Font.font(28));
        iconCircle.getChildren().add(iconLabel);

        // Title
        Label titleLabel = new Label(title.substring(3)); // Remove emoji
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        // Description
        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        descLabel.setWrapText(true);
        descLabel.setAlignment(Pos.CENTER);
        descLabel.setMaxWidth(220);

        card.getChildren().addAll(iconCircle, titleLabel, descLabel);

        // Hover Effects
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: " + color + "10; " +
                "-fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 8); " +
                "-fx-cursor: hand;"
            );
        });

        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5); " +
                "-fx-cursor: hand;"
            );
        });

        card.setOnMouseClicked(e -> action.run());

        return card;
    }

    private VBox createReportDisplaySection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(25));
        section.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 15; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);"
        );

        // Display Header
        HBox displayHeader = new HBox(15);
        displayHeader.setAlignment(Pos.CENTER_LEFT);

        reportTitleLabel = new Label("Select a report type above to generate");
        reportTitleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        reportTitleLabel.setTextFill(Color.web("#2c3e50"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(25, 25);
        progressIndicator.setVisible(false);

        Button clearBtn = new Button("🗑️ Clear");
        clearBtn.setStyle(
            "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
            "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand;"
        );
        clearBtn.setOnAction(e -> clearReport());

        displayHeader.getChildren().addAll(reportTitleLabel, spacer, progressIndicator, clearBtn);

        // Report Text Area with custom styling
        reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setPrefRowCount(25);
        reportArea.setStyle(
            "-fx-font-family: 'Courier New'; " +
            "-fx-font-size: 13px; " +
            "-fx-background-color: #f8f9fa; " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 10; " +
            "-fx-border-width: 1; " +
            "-fx-padding: 15;"
        );
        reportArea.setPromptText("Report content will appear here...");
        
        VBox.setVgrow(reportArea, Priority.ALWAYS);

        section.getChildren().addAll(displayHeader, reportArea);
        return section;
    }

    private void generateTicketSummary() {
        generateReport("Ticket Summary Report", () -> reportService.generateTicketSummaryReport());
    }

    private void generatePriorityReport() {
        generateReport("Priority Distribution Report", () -> reportService.generatePriorityReport());
    }

    private void generateUserActivity() {
        generateReport("User Activity Report", () -> reportService.generateUserActivityReport());
    }

    private void generateAgentPerformance() {
        generateReport("Agent Performance Report", () -> reportService.generateAgentPerformanceReport());
    }

    private void generateComprehensive() {
        generateReport("Comprehensive System Report", () -> reportService.generateComprehensiveReport());
    }

    private void generateReport(String title, ReportGenerator generator) {
        reportTitleLabel.setText("📊 " + title);
        progressIndicator.setVisible(true);
        exportBtn.setDisable(true);
        reportArea.clear();

        // Simulate async report generation
        new Thread(() -> {
            try {
                Thread.sleep(500); // Simulate processing
                String report = generator.generate();
                
                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    reportArea.setText(report);
                    exportBtn.setDisable(false);
                    
                    // Animate the report appearance
                    FadeTransition fade = new FadeTransition(Duration.millis(400), reportArea);
                    fade.setFromValue(0.3);
                    fade.setToValue(1.0);
                    fade.play();
                    
                    showSuccessToast("✓ Report generated successfully!");
                });
                
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    showError("Error generating report: " + e.getMessage());
                });
            }
        }).start();
    }

    private void clearReport() {
        reportArea.clear();
        reportTitleLabel.setText("Select a report type above to generate");
        exportBtn.setDisable(true);
        
        FadeTransition fade = new FadeTransition(Duration.millis(300), reportArea);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> {
            reportArea.setOpacity(1.0);
        });
        fade.play();
    }

    private void exportReport() {
        if (reportArea.getText().isEmpty()) {
            showError("No report to export!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export Report");
        alert.setHeaderText("Export Functionality");
        alert.setContentText(
            "Report export feature coming soon!\n\n" +
            "Planned formats:\n" +
            "• PDF\n" +
            "• CSV\n" +
            "• Excel\n" +
            "• Plain Text"
        );
        alert.showAndWait();
    }

    private void showSuccessToast(String message) {
        // Simple success indicator
        Label toast = new Label(message);
        toast.setStyle(
            "-fx-background-color: #27ae60; " +
            "-fx-text-fill: white; " +
            "-fx-padding: 10 20; " +
            "-fx-background-radius: 8; " +
            "-fx-font-size: 13px;"
        );
        
        StackPane toastContainer = new StackPane(toast);
        toastContainer.setAlignment(Pos.TOP_CENTER);
        toastContainer.setPadding(new Insets(10, 0, 0, 0));
        
        // This would need proper implementation with stage overlay
        System.out.println(message);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Report Generation Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FunctionalInterface
    private interface ReportGenerator {
        String generate() throws Exception;
    }
}