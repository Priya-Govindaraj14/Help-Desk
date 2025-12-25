package com.helpdesk.ui;

import com.helpdesk.model.User;
import com.helpdesk.service.NotificationService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public abstract class DashboardFrame {
    
    protected Stage stage;
    protected User currentUser;
    protected NotificationService notificationService;
    
    protected BorderPane mainLayout;
    protected VBox sidebar;
    protected StackPane contentArea;
    protected HBox topBar;
    protected Label notificationBadge;

    public DashboardFrame(Stage stage, User currentUser) {
        this.stage = stage;
        this.currentUser = currentUser;
        this.notificationService = new NotificationService();
    }

    public void show() {
        mainLayout = new BorderPane();
        
        // Create top bar
        topBar = createTopBar();
        mainLayout.setTop(topBar);
        
        // Create sidebar
        sidebar = createSidebar();
        mainLayout.setLeft(sidebar);
        
        // Create content area
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));
        contentArea.setStyle("-fx-background-color: #f5f5f5;");
        mainLayout.setCenter(contentArea);
        
        // Load initial panel
        loadInitialPanel();
        
        Scene scene = new Scene(mainLayout, 1200, 700);
        stage.setScene(scene);
        stage.setTitle(getTitle());
        stage.show();
        
        // Update notification badge
        updateNotificationBadge();
    }

    protected HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #2c3e50;");

        Label appTitle = new Label("Helpdesk Management System");
        appTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        appTitle.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Notification Button
        Button notificationBtn = new Button("🔔");
        notificationBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 16px;");
        
        notificationBadge = new Label("");
        notificationBadge.setStyle("-fx-background-color: red; -fx-text-fill: white; " +
                                  "-fx-background-radius: 10; -fx-padding: 2 6 2 6; -fx-font-size: 10px;");
        notificationBadge.setVisible(false);
        
        StackPane notificationStack = new StackPane(notificationBtn, notificationBadge);
        StackPane.setAlignment(notificationBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(notificationBadge, new Insets(0, 0, 0, 15));
        
        notificationBtn.setOnAction(e -> showNotifications());

        // User Info
        Label userLabel = new Label(currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        userLabel.setTextFill(Color.WHITE);
        userLabel.setFont(Font.font("Arial", 14));

        // Logout Button
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        logoutBtn.setOnAction(e -> handleLogout());

        topBar.getChildren().addAll(appTitle, spacer, notificationStack, userLabel, logoutBtn);
        return topBar;
    }

    protected VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #34495e;");
        
        // Add menu items (to be implemented by subclasses)
        addMenuItems(sidebar);
        
        return sidebar;
    }

    protected Button createMenuButton(String text, String icon) {
        Button btn = new Button(icon + " " + text);
        btn.setPrefWidth(180);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                    "-fx-font-size: 14px; -fx-padding: 10;");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10;"));
        
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10;"));
        
        return btn;
    }

    protected void switchPanel(Region panel) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(panel);
    }

    protected void showNotifications() {
        try {
            int unreadCount = notificationService.getUnreadCount(currentUser.getUserId());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Notifications");
            alert.setHeaderText("You have " + unreadCount + " unread notifications");
            alert.setContentText("Opening notifications panel...");
            alert.showAndWait();
            
            // Mark as read
            notificationService.markAllAsRead(currentUser.getUserId());
            updateNotificationBadge();
        } catch (Exception e) {
            showError("Error loading notifications: " + e.getMessage());
        }
    }

    protected void updateNotificationBadge() {
        try {
            int unreadCount = notificationService.getUnreadCount(currentUser.getUserId());
            if (unreadCount > 0) {
                notificationBadge.setText(String.valueOf(unreadCount));
                notificationBadge.setVisible(true);
            } else {
                notificationBadge.setVisible(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Confirm Logout");
        alert.setContentText("Are you sure you want to logout?");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                stage.close();
                // Reopen login window
                Stage loginStage = new Stage();
                new LoginFrame(loginStage).show();
            }
        });
    }

    protected void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("An error occurred");
        alert.setContentText(message);
        alert.showAndWait();
    }

    protected void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText("Operation Successful");
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Abstract methods to be implemented by subclasses
    protected abstract void addMenuItems(VBox sidebar);
    protected abstract void loadInitialPanel();
    protected abstract String getTitle();
}