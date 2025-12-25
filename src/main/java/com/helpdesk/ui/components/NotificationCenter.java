package com.helpdesk.ui.components;

import com.helpdesk.model.Notification;
import com.helpdesk.ui.agent.TicketDetailsPanel;
import com.helpdesk.service.NotificationService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.animation.*;
import javafx.util.Duration;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Notification center component with clickable items that open TicketDetailsPanel.
 */
public class NotificationCenter extends VBox {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, HH:mm");

    private final NotificationService notificationService;
    private final UserContext currentUser; // placeholder - replace with your User holder
    private final VBox notificationsContainer;
    private final Label badgeLabel;
    private final Button notificationButton;
    private boolean isOpen = false;

    // NOTE: replace UserContext with your actual user type; below I use a minimal placeholder.
    public static class UserContext {
        private final int userId;
        public UserContext(int userId) { this.userId = userId; }
        public int getUserId() { return userId; }
    }

    public NotificationCenter(UserContext currentUser) {
        this.currentUser = currentUser;
        this.notificationService = new NotificationService();

        this.setAlignment(Pos.TOP_RIGHT);
        this.setPrefWidth(350);

        // notification button
        HBox buttonContainer = new HBox();
        buttonContainer.setAlignment(Pos.CENTER_RIGHT);

        notificationButton = new Button("🔔");
        notificationButton.setStyle("-fx-background-color: white; -fx-font-size: 24px; -fx-padding: 10 15; -fx-background-radius: 25;");
        notificationButton.setOnAction(e -> toggleNotifications());

        badgeLabel = new Label("0");
        badgeLabel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 10;");
        badgeLabel.setVisible(false);
        badgeLabel.setTranslateX(-15);
        badgeLabel.setTranslateY(-5);

        StackPane buttonStack = new StackPane(notificationButton, badgeLabel);
        buttonStack.setAlignment(Pos.TOP_RIGHT);

        // dropdown panel
        VBox dropdownPanel = new VBox(0);
        dropdownPanel.setVisible(false);
        dropdownPanel.setManaged(false);
        dropdownPanel.setPrefWidth(350);
        dropdownPanel.setMaxHeight(500);
        dropdownPanel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);");
        dropdownPanel.setTranslateY(10);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12 12 0 0; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 2 0;");

        Label headerLabel = new Label("Notifications");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        headerLabel.setTextFill(Color.web("#2c3e50"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button markAllBtn = new Button("Mark all read");
        markAllBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; -fx-font-size: 12px;");
        markAllBtn.setOnAction(e -> markAllAsRead());

        header.getChildren().addAll(headerLabel, spacer, markAllBtn);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");

        notificationsContainer = new VBox(0);
        scrollPane.setContent(notificationsContainer);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        dropdownPanel.getChildren().addAll(header, scrollPane);
        this.getChildren().addAll(buttonStack, dropdownPanel);

        // initial load
        loadNotifications();
        startAutoRefresh();
    }

    private void toggleNotifications() {
        VBox dropdownPanel = (VBox) this.getChildren().get(1);
        if (isOpen) {
            FadeTransition ft = new FadeTransition(Duration.millis(200), dropdownPanel);
            ft.setFromValue(1.0);
            ft.setToValue(0.0);
            ft.setOnFinished(e -> { dropdownPanel.setVisible(false); dropdownPanel.setManaged(false); });
            ft.play();
            isOpen = false;
        } else {
            dropdownPanel.setVisible(true);
            dropdownPanel.setManaged(true);
            dropdownPanel.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(200), dropdownPanel);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.play();
            isOpen = true;
            loadNotifications();
        }
    }

    private void loadNotifications() {
        Platform.runLater(() -> {
            notificationsContainer.getChildren().clear();
            try {
                List<Notification> notifications = notificationService.getUserNotifications(currentUser.getUserId());
                if (notifications.isEmpty()) {
                    showEmptyState();
                } else {
                    long unread = notifications.stream().filter(n -> !n.isRead()).count();
                    updateBadge((int) unread);
                    for (Notification notification : notifications) {
                        notificationsContainer.getChildren().add(createNotificationItem(notification));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                showErrorState();
            }
        });
    }

    private HBox createNotificationItem(Notification notification) {
        HBox item = new HBox(12);
        item.setPadding(new Insets(15, 20, 15, 20));
        item.setAlignment(Pos.CENTER_LEFT);
        item.setStyle("-fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");

        if (!notification.isRead()) {
            item.setStyle("-fx-background-color: #ebf5fb; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");
        }

        Label icon = new Label(getNotificationIcon(notification.getMessage()));
        icon.setFont(Font.font(24));
        icon.setMinWidth(35);

        VBox content = new VBox(5);
        HBox.setHgrow(content, Priority.ALWAYS);

        Label messageLabel = new Label(notification.getMessage());
        messageLabel.setFont(Font.font("Segoe UI", notification.isRead() ? FontWeight.NORMAL : FontWeight.BOLD, 13));
        messageLabel.setTextFill(Color.web(notification.isRead() ? "#7f8c8d" : "#2c3e50"));
        messageLabel.setWrapText(true);

        Label timeLabel = new Label(notification.getCreatedAt() != null ? notification.getCreatedAt().format(TIME_FORMAT) : "Just now");
        timeLabel.setFont(Font.font("Segoe UI", 11));
        timeLabel.setTextFill(Color.web("#95a5a6"));

        content.getChildren().addAll(messageLabel, timeLabel);

        VBox indicator = new VBox();
        indicator.setMinWidth(8);
        indicator.setMaxWidth(8);
        indicator.setPrefHeight(8);
        indicator.setStyle("-fx-background-color: #3498db; -fx-background-radius: 4;");
        indicator.setVisible(!notification.isRead());

        item.getChildren().addAll(icon, content, indicator);

        item.setOnMouseClicked(e -> {
            try {
                if (notification.getTicketId() != null) {
                    TicketDetailsPanel panel = new TicketDetailsPanel(notification.getTicketId());
                    panel.show();
                }
                if (!notification.isRead()) {
                    notificationService.markAsRead(notification.getId());
                }
                loadNotifications();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        item.setOnMouseEntered(e -> {
            item.setCursor(Cursor.HAND);
            item.setStyle("-fx-background-color: #d6eaf8; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");
        });

        item.setOnMouseExited(e -> {
            if (!notification.isRead()) {
                item.setStyle("-fx-background-color: #ebf5fb; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");
            } else {
                item.setStyle("-fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");
            }
        });

        return item;
    }

    private void showEmptyState() {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(50));
        Label icon = new Label("🔕");
        icon.setFont(Font.font(48));
        Label label = new Label("No notifications");
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 16));
        label.setTextFill(Color.web("#95a5a6"));
        emptyBox.getChildren().addAll(icon, label);
        notificationsContainer.getChildren().add(emptyBox);
        updateBadge(0);
    }

    private void showErrorState() {
        VBox errorBox = new VBox(10);
        errorBox.setAlignment(Pos.CENTER);
        errorBox.setPadding(new Insets(30));
        Label icon = new Label("⚠️");
        icon.setFont(Font.font(36));
        Label label = new Label("Error loading notifications");
        label.setFont(Font.font("Segoe UI", 14));
        label.setTextFill(Color.web("#e74c3c"));
        errorBox.getChildren().addAll(icon, label);
        notificationsContainer.getChildren().add(errorBox);
    }

    private void markAllAsRead() {
        try {
            notificationService.markAllAsRead(currentUser.getUserId());
            loadNotifications();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateBadge(int count) {
        if (count > 0) {
            badgeLabel.setText(String.valueOf(count > 99 ? "99+" : count));
            badgeLabel.setVisible(true);
            ScaleTransition st = new ScaleTransition(Duration.millis(300), badgeLabel);
            st.setFromX(0.8);
            st.setFromY(0.8);
            st.setToX(1.0);
            st.setToY(1.0);
            st.setCycleCount(2);
            st.setAutoReverse(true);
            st.play();
        } else {
            badgeLabel.setVisible(false);
        }
    }

    private void startAutoRefresh() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
            if (!isOpen) {
                try {
                    int unread = notificationService.getUnreadCount(currentUser.getUserId());
                    updateBadge(unread);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private String getNotificationIcon(String message) {
        if (message == null) return "📢";
        String lower = message.toLowerCase();
        if (lower.contains("assigned")) return "👤";
        if (lower.contains("created")) return "🎫";
        if (lower.contains("updated") || lower.contains("changed")) return "🔄";
        if (lower.contains("resolved") || lower.contains("closed")) return "✅";
        if (lower.contains("comment") || lower.contains("replied")) return "💬";
        if (lower.contains("urgent") || lower.contains("priority")) return "🔥";
        return "📢";
    }

    public void refresh() {
        loadNotifications();
    }
}
