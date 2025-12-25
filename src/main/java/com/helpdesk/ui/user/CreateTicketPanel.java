package com.helpdesk.ui.user;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.TicketService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.animation.*;
import javafx.util.Duration;

public class CreateTicketPanel extends VBox {

    private User currentUser;
    private TicketService ticketService;
    private Runnable onTicketCreated;

    // Form fields
    private TextField titleField;
    private TextArea descriptionArea;
    private ComboBox<String> priorityCombo;
    private ComboBox<String> categoryCombo;
    private Button submitButton;
    private Button clearButton;
    private Label charCountLabel;
    private ProgressBar progressBar;

    public CreateTicketPanel(User currentUser) {
        this.currentUser = currentUser;
        this.ticketService = new TicketService();

        // FULL SCREEN + SCROLL
        this.setFillWidth(true);
        this.setPrefSize(Double.MAX_VALUE, Double.MAX_VALUE);

        initializeUI();
    }

    public void setOnTicketCreated(Runnable callback) {
        this.onTicketCreated = callback;
    }

    private void initializeUI() {
        this.setSpacing(0);
        this.setPadding(new Insets(0));
        this.setStyle("-fx-background-color: #f0f2f5;");
        this.setAlignment(Pos.TOP_CENTER);

        // Main content container
        VBox mainContainer = new VBox(30);
        mainContainer.setPadding(new Insets(40, 50, 40, 50));
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.setFillWidth(true);
        mainContainer.setMaxWidth(900);

        // Header
        mainContainer.getChildren().add(createHeaderSection());

        // Form Card
        mainContainer.getChildren().add(createFormCard());

        // Progress bar
        progressBar = new ProgressBar();
        progressBar.setPrefWidth(800);
        progressBar.setVisible(false);
        progressBar.setStyle("-fx-accent: #3498db;");
        mainContainer.getChildren().add(progressBar);

        // ⭐ Add scrolling for full screen
        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        scrollPane.setPadding(new Insets(0));

        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        this.getChildren().add(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private VBox createHeaderSection() {
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);

        Label icon = new Label("🎫");
        icon.setFont(Font.font(56));

        Label title = new Label("Create New Support Ticket");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        title.setTextFill(Color.web("#2c3e50"));

        Label subtitle = new Label("We're here to help! Describe your issue and we'll get back to you soon.");
        subtitle.setFont(Font.font("Segoe UI", 15));
        subtitle.setTextFill(Color.web("#7f8c8d"));
        subtitle.setWrapText(true);
        subtitle.setAlignment(Pos.CENTER);

        header.getChildren().addAll(icon, title, subtitle);
        return header;
    }

    private VBox createFormCard() {
        VBox card = new VBox(25);
        card.setPadding(new Insets(40));
        card.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 20; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 5);");

        card.getChildren().add(createTitleField());
        card.getChildren().add(createDescriptionField());

        HBox selectionRow = new HBox(20);
        selectionRow.getChildren().addAll(createPriorityField(), createCategoryField());
        HBox.setHgrow(selectionRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(selectionRow.getChildren().get(1), Priority.ALWAYS);

        card.getChildren().add(selectionRow);
        card.getChildren().add(createActionButtons());

        return card;
    }

    private VBox createTitleField() {
        VBox container = new VBox(8);

        Label label = new Label("Title *");
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.web("#2c3e50"));

        titleField = new TextField();
        titleField.setPromptText("Brief description of your issue");
        titleField.setPrefHeight(45);

        titleField.setStyle("-fx-font-size: 14px; -fx-background-radius: 8; " +
                "-fx-border-color: #dfe6e9; -fx-border-radius: 8; -fx-border-width: 2; -fx-padding: 10;");

        titleField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            titleField.setStyle(
                    newVal ?
                            "-fx-font-size: 14px; -fx-background-radius: 8; -fx-border-color: #3498db; -fx-border-width: 2; -fx-padding: 10;" :
                            "-fx-font-size: 14px; -fx-background-radius: 8; -fx-border-color: #dfe6e9; -fx-border-width: 2; -fx-padding: 10;"
            );
        });

        container.getChildren().addAll(label, titleField);
        return container;
    }

    private VBox createDescriptionField() {
        VBox container = new VBox(8);

        HBox labelRow = new HBox();
        labelRow.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label("Description *");
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.web("#2c3e50"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        charCountLabel = new Label("0 / 1000");
        charCountLabel.setFont(Font.font("Segoe UI", 12));
        charCountLabel.setTextFill(Color.web("#95a5a6"));

        labelRow.getChildren().addAll(label, spacer, charCountLabel);

        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Please provide detailed information about your issue...");
        descriptionArea.setPrefRowCount(6);
        descriptionArea.setWrapText(true);

        descriptionArea.setStyle("-fx-font-size: 14px; -fx-background-radius: 8; " +
                "-fx-border-color: #dfe6e9; -fx-border-radius: 8; -fx-border-width: 2; -fx-padding: 12;");

        descriptionArea.textProperty().addListener((obs, oldText, newText) -> {
            int length = newText.length();
            charCountLabel.setText(length + " / 1000");

            if (length > 1000) {
                descriptionArea.setText(oldText);
                charCountLabel.setTextFill(Color.web("#e74c3c"));
            } else if (length > 900) {
                charCountLabel.setTextFill(Color.web("#e67e22"));
            } else {
                charCountLabel.setTextFill(Color.web("#95a5a6"));
            }
        });

        descriptionArea.focusedProperty().addListener((obs, o, n) -> {
            descriptionArea.setStyle(
                    n ?
                            "-fx-font-size: 14px; -fx-background-radius: 8; -fx-border-color: #3498db; -fx-border-width: 2; -fx-padding: 12;" :
                            "-fx-font-size: 14px; -fx-background-radius: 8; -fx-border-color: #dfe6e9; -fx-border-width: 2; -fx-padding: 12;"
            );
        });

        container.getChildren().addAll(labelRow, descriptionArea);
        return container;
    }

    private VBox createPriorityField() {
        VBox container = new VBox(8);

        Label label = new Label("Priority *");
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.web("#2c3e50"));

        priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll("LOW", "MEDIUM", "HIGH", "URGENT");
        priorityCombo.setValue("MEDIUM");
        priorityCombo.setPrefHeight(45);

        container.getChildren().addAll(label, priorityCombo);
        return container;
    }

    private VBox createCategoryField() {
        VBox container = new VBox(8);

        Label label = new Label("Category *");
        label.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        label.setTextFill(Color.web("#2c3e50"));

        categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Technical", "Billing", "Account", "General", "Other");
        categoryCombo.setValue("General");
        categoryCombo.setPrefHeight(45);

        container.getChildren().addAll(label, categoryCombo);
        return container;
    }

    private HBox createActionButtons() {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        clearButton = new Button("Clear Form");
        clearButton.setPrefSize(180, 50);

        clearButton.setOnAction(e -> clearForm());

        submitButton = new Button("Submit Ticket →");
        submitButton.setPrefSize(220, 50);

        submitButton.setOnAction(e -> submitTicket());

        buttonBox.getChildren().addAll(clearButton, submitButton);
        return buttonBox;
    }


    // === SUBMIT LOGIC (UNCHANGED) ===
    private void submitTicket() {
        if (!validateForm()) return;

        submitButton.setDisable(true);
        progressBar.setVisible(true);

        try {
            Ticket ticket = new Ticket();
            ticket.setTitle(titleField.getText().trim());
            ticket.setDescription(descriptionArea.getText().trim());
            ticket.setPriority(priorityCombo.getValue());
            ticket.setCategory(categoryCombo.getValue());
            ticket.setUserId(currentUser.getUserId());

            ticketService.createTicket(ticket);

            showSuccessAnimation();

            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(e -> {
                clearForm();
                submitButton.setDisable(false);
                progressBar.setVisible(false);

                if (onTicketCreated != null) onTicketCreated.run();
            });
            pause.play();

        } catch (Exception e) {
            submitButton.setDisable(false);
            progressBar.setVisible(false);
            showErrorAlert("Failed to create ticket: " + e.getMessage());
        }
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (titleField.getText().trim().isEmpty())
            errors.append("• Title is required\n");

        if (descriptionArea.getText().trim().isEmpty())
            errors.append("• Description is required\n");
        else if (descriptionArea.getText().length() < 10)
            errors.append("• Description must be at least 10 characters\n");

        if (errors.length() > 0) {
            showValidationAlert(errors.toString());
            return false;
        }
        return true;
    }

    private void clearForm() {
        titleField.clear();
        descriptionArea.clear();
        priorityCombo.setValue("MEDIUM");
        categoryCombo.setValue("General");
        charCountLabel.setText("0 / 1000");
    }

    private void showSuccessAnimation() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText("🎉 Ticket Created Successfully!");
        alert.setContentText("Your support ticket has been submitted.");
        alert.showAndWait();
    }

    private void showValidationAlert(String errors) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validation Error");
        alert.setContentText(errors);
        alert.showAndWait();
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
