package com.helpdesk.ui.components;

import com.helpdesk.model.Ticket;

import com.helpdesk.model.StatusHistory;
import com.helpdesk.dao.impl.StatusHistoryDAO;
import com.helpdesk.database.DatabaseConnection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Visual timeline component showing ticket status history
 * Can be embedded in ticket detail views
 */
public class TicketStatusTimeline extends VBox {
    
    private static final DateTimeFormatter DATE_FORMAT = 
        DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    
    private Ticket ticket;
    private VBox timelineContainer;
    private HBox statusProgressBar;
    
    public TicketStatusTimeline(Ticket ticket) {
        this.ticket = ticket;
        initializeUI();
        loadTimeline();
    }
    
    private void initializeUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(20));
        this.setStyle("-fx-background-color: white; " +
                     "-fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        
        // Header
        Label headerLabel = new Label("📊 Status Timeline");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        headerLabel.setTextFill(Color.web("#2c3e50"));
        
        // Progress bar showing current status
        statusProgressBar = createStatusProgressBar();
        
        // Timeline container
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setMaxHeight(400);
        
        timelineContainer = new VBox(0);
        scrollPane.setContent(timelineContainer);
        
        this.getChildren().addAll(headerLabel, statusProgressBar, scrollPane);
    }
    
    private HBox createStatusProgressBar() {
        HBox progressBar = new HBox();
        progressBar.setAlignment(Pos.CENTER);
        progressBar.setSpacing(0);
        progressBar.setPadding(new Insets(15, 0, 15, 0));
        
        String[] statuses = {"OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"};
        String currentStatus = ticket.getStatus();
        
        int currentIndex = java.util.Arrays.asList(statuses).indexOf(currentStatus);
        
        for (int i = 0; i < statuses.length; i++) {
            VBox statusBox = new VBox(8);
            statusBox.setAlignment(Pos.CENTER);
            
            // Circle indicator
            Circle circle = new Circle(20);
            if (i <= currentIndex) {
                circle.setFill(Color.web(getStatusColor(statuses[i])));
            } else {
                circle.setFill(Color.web("#ecf0f1"));
            }
            circle.setStroke(Color.web("#bdc3c7"));
            circle.setStrokeWidth(2);
            
            // Status label
            Label statusLabel = new Label(statuses[i].replace("_", " "));
            statusLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 11));
            if (i <= currentIndex) {
                statusLabel.setTextFill(Color.web("#2c3e50"));
                statusLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            } else {
                statusLabel.setTextFill(Color.web("#95a5a6"));
            }
            
            statusBox.getChildren().addAll(circle, statusLabel);
            progressBar.getChildren().add(statusBox);
            
            // Add connector line between statuses
            if (i < statuses.length - 1) {
                Region line = new Region();
                line.setPrefHeight(2);
                line.setPrefWidth(60);
                if (i < currentIndex) {
                    line.setStyle("-fx-background-color: " + getStatusColor(statuses[i]) + ";");
                } else {
                    line.setStyle("-fx-background-color: #ecf0f1;");
                }
                line.setTranslateY(-15);
                progressBar.getChildren().add(line);
            }
        }
        
        return progressBar;
    }
    
    private void loadTimeline() {
        try (Connection conn = new DatabaseConnection().getConnection()) {
            StatusHistoryDAO historyDAO = new StatusHistoryDAO(conn);
            List<StatusHistory> history = historyDAO.findByTicketId(ticket.getTicketId());
            
            if (history.isEmpty()) {
                // Show initial creation event
                timelineContainer.getChildren().add(createTimelineEvent(
                    "Ticket Created",
                    "Created by User #" + ticket.getUserId(),
                    ticket.getCreatedAt() != null ? ticket.getCreatedAt() : LocalDateTime.now(),
                    "#3498db",
                    true,
                    true
                ));
                
                // Current status
                timelineContainer.getChildren().add(createTimelineEvent(
                    "Current Status: " + ticket.getStatus(),
                    "Waiting for update",
                    LocalDateTime.now(),
                    getStatusColor(ticket.getStatus()),
                    false,
                    false
                ));
            } else {
                // Add creation event
                timelineContainer.getChildren().add(createTimelineEvent(
                    "Ticket Created",
                    "Created by User #" + ticket.getUserId(),
                    ticket.getCreatedAt() != null ? ticket.getCreatedAt() : LocalDateTime.now(),
                    "#3498db",
                    true,
                    true
                ));
                
                // Add all status changes
                for (int i = 0; i < history.size(); i++) {
                    StatusHistory event = history.get(i);
                    boolean isLast = (i == history.size() - 1);
                    
                    String title = "Status Changed: " + event.getOldStatus() + " → " + event.getNewStatus();
                    String subtitle = event.getComment() != null && !event.getComment().isEmpty() 
                        ? event.getComment() 
                        : "Changed by User #" + event.getChangedBy();
                    
                    timelineContainer.getChildren().add(createTimelineEvent(
                        title,
                        subtitle,
                        event.getChangedAt(),
                        getStatusColor(event.getNewStatus()),
                        !isLast,
                        true
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Label errorLabel = new Label("⚠️ Error loading timeline");
            errorLabel.setTextFill(Color.web("#e74c3c"));
            timelineContainer.getChildren().add(errorLabel);
        }
    }
    
    private HBox createTimelineEvent(String title, String subtitle, LocalDateTime timestamp, 
                                     String color, boolean showLine, boolean showTime) {
        HBox event = new HBox(15);
        event.setPadding(new Insets(0, 0, 20, 0));
        event.setAlignment(Pos.TOP_LEFT);
        
        // Left side: dot and line
        VBox leftSide = new VBox(0);
        leftSide.setAlignment(Pos.TOP_CENTER);
        leftSide.setMinWidth(30);
        leftSide.setMaxWidth(30);
        
        Circle dot = new Circle(8);
        dot.setFill(Color.web(color));
        dot.setStroke(Color.web(color + "80"));
        dot.setStrokeWidth(3);
        
        leftSide.getChildren().add(dot);
        
        if (showLine) {
            Region line = new Region();
            line.setMinWidth(2);
            line.setPrefWidth(2);
            line.setPrefHeight(60);
            line.setStyle("-fx-background-color: " + color + "30;");
            leftSide.getChildren().add(line);
        }
        
        // Right side: content
        VBox content = new VBox(5);
        VBox.setVgrow(content, Priority.ALWAYS);
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titleLabel.setTextFill(Color.web("#2c3e50"));
        titleLabel.setWrapText(true);
        
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setFont(Font.font("Segoe UI", 13));
        subtitleLabel.setTextFill(Color.web("#7f8c8d"));
        subtitleLabel.setWrapText(true);
        
        content.getChildren().addAll(titleLabel, subtitleLabel);
        
        if (showTime && timestamp != null) {
            Label timeLabel = new Label("🕐 " + timestamp.format(DATE_FORMAT));
            timeLabel.setFont(Font.font("Segoe UI", 11));
            timeLabel.setTextFill(Color.web("#95a5a6"));
            content.getChildren().add(timeLabel);
        }
        
        event.getChildren().addAll(leftSide, content);
        return event;
    }
    
    public void refresh() {
        timelineContainer.getChildren().clear();
        statusProgressBar.getChildren().clear();
        statusProgressBar.getChildren().add(createStatusProgressBar());
        loadTimeline();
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