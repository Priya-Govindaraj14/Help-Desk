package com.helpdesk.ui;

import com.helpdesk.model.User;
import com.helpdesk.service.AuthenticationService;
import com.helpdesk.ui.admin.AdminDashboard;
import com.helpdesk.ui.agent.AgentDashboard;
import com.helpdesk.ui.user.UserDashboard;
import com.helpdesk.util.Constants;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.prefs.Preferences;

public class LoginFrame {
    
    private Stage stage;
    private AuthenticationService authService;
    
    private TextField usernameField;
    private PasswordField passwordField;
    private TextField passwordVisibleField;
    private Label messageLabel;
    private CheckBox rememberMeCheckbox;
    private CheckBox showPasswordCheckbox;
    private Button loginButton;
    private ProgressIndicator progressIndicator;
    
    // Preferences for Remember Me
    private Preferences prefs;
    private static final String PREF_USERNAME = "saved_username";
    private static final String PREF_REMEMBER = "remember_me";

    public LoginFrame(Stage stage) {
        this.stage = stage;
        this.authService = new AuthenticationService();
        this.prefs = Preferences.userNodeForPackage(LoginFrame.class);
    }

    public void show() {
        VBox root = createLoginUI();
        
        Scene scene = new Scene(root, 450, 600);
        scene.setFill(Color.TRANSPARENT);
        
        stage.setScene(scene);
        stage.setTitle("Helpdesk Management System - Login");
        stage.setResizable(false);
        stage.show();
        
        // Load saved credentials if Remember Me was checked
        loadSavedCredentials();
        
        // Add entrance animation
        playEntranceAnimation(root);
    }

    private VBox createLoginUI() {
        VBox container = new VBox(25);
        container.setPadding(new Insets(40));
        container.setAlignment(Pos.CENTER);
        container.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #667eea 0%, #764ba2 100%);" +
            "-fx-background-radius: 0;"
        );

        // ============ HEADER SECTION ============
        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER);
        
        // Icon/Logo
        Label iconLabel = new Label("🎫");
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        iconLabel.setTextFill(Color.WHITE);
        
        // Title
        Label titleLabel = new Label("Helpdesk System");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");

        // Subtitle
        Label subtitleLabel = new Label("Login to continue");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setTextFill(Color.rgb(255, 255, 255, 0.9));

        headerBox.getChildren().addAll(iconLabel, titleLabel, subtitleLabel);

        // ============ LOGIN FORM PANEL ============
        VBox formPanel = new VBox(18);
        formPanel.setPadding(new Insets(35, 30, 35, 30));
        formPanel.setAlignment(Pos.CENTER);
        formPanel.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0, 0, 5);"
        );
        formPanel.setMaxWidth(370);

        // Username Field
        VBox usernameBox = createFieldBox("Username", "👤");
        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        styleTextField(usernameField);
        usernameBox.getChildren().add(usernameField);

        // Password Field with Toggle Visibility
        VBox passwordBox = createFieldBox("Password", "🔒");
        
        // Create both password fields
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        styleTextField(passwordField);
        
        passwordVisibleField = new TextField();
        passwordVisibleField.setPromptText("Enter your password");
        styleTextField(passwordVisibleField);
        passwordVisibleField.setManaged(false);
        passwordVisibleField.setVisible(false);
        
        // Bind the text properties
        passwordField.textProperty().bindBidirectional(passwordVisibleField.textProperty());
        
        // Stack them on top of each other
        StackPane passwordStack = new StackPane();
        passwordStack.getChildren().addAll(passwordField, passwordVisibleField);
        
        passwordBox.getChildren().add(passwordStack);

        // Show Password Checkbox
        showPasswordCheckbox = new CheckBox("Show password");
        showPasswordCheckbox.setFont(Font.font("Arial", 11));
        showPasswordCheckbox.setTextFill(Color.web("#666666"));
        showPasswordCheckbox.setOnAction(e -> togglePasswordVisibility());

        // Remember Me Checkbox
        rememberMeCheckbox = new CheckBox("Remember me");
        rememberMeCheckbox.setFont(Font.font("Arial", 11));
        rememberMeCheckbox.setTextFill(Color.web("#666666"));

        // Options Row (Remember Me + Forgot Password)
        HBox optionsBox = new HBox(10);
        optionsBox.setAlignment(Pos.CENTER_LEFT);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Hyperlink forgotPasswordLink = new Hyperlink("Forgot password?");
        forgotPasswordLink.setFont(Font.font("Arial", 11));
        forgotPasswordLink.setTextFill(Color.web("#667eea"));
        forgotPasswordLink.setOnAction(e -> showForgotPasswordDialog());
        
        optionsBox.getChildren().addAll(rememberMeCheckbox, spacer, forgotPasswordLink);

        // Message Label (for errors/success)
        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(310);
        messageLabel.setVisible(false);
        messageLabel.setAlignment(Pos.CENTER);

        // Login Button with Loading Indicator
        StackPane loginButtonStack = new StackPane();
        
        loginButton = new Button("Login");
        loginButton.setPrefWidth(310);
        loginButton.setPrefHeight(45);
        loginButton.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        loginButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);"
        );
        
        // Hover effect
        loginButton.setOnMouseEntered(e -> 
            loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #5568d3, #6a3f8f);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 25;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 12, 0, 0, 3);"
            )
        );
        
        loginButton.setOnMouseExited(e -> 
            loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 25;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);"
            )
        );
        
        loginButton.setOnAction(e -> handleLogin());
        
        // Progress Indicator
        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(30, 30);
        progressIndicator.setVisible(false);
        
        loginButtonStack.getChildren().addAll(loginButton, progressIndicator);

        // Role Info Section
        VBox roleInfoBox = createRoleInfoBox();

        // Register Link
        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);
        
        Label noAccountLabel = new Label("Don't have an account?");
        noAccountLabel.setFont(Font.font("Arial", 12));
        noAccountLabel.setTextFill(Color.web("#666666"));
        
        Hyperlink registerLink = new Hyperlink("Register here");
        registerLink.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        registerLink.setTextFill(Color.web("#667eea"));
        registerLink.setOnAction(e -> showRegisterDialog());
        
        registerBox.getChildren().addAll(noAccountLabel, registerLink);

        // Add Enter key support
        passwordField.setOnAction(e -> handleLogin());
        passwordVisibleField.setOnAction(e -> handleLogin());

        // Add all components to form panel
        formPanel.getChildren().addAll(
            usernameBox,
            passwordBox,
            showPasswordCheckbox,
            optionsBox,
            messageLabel,
            loginButtonStack,
            roleInfoBox,
            registerBox
        );

        container.getChildren().addAll(headerBox, formPanel);

        return container;
    }

    private VBox createFieldBox(String labelText, String icon) {
        VBox box = new VBox(8);
        
        HBox labelBox = new HBox(5);
        labelBox.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", 14));
        
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        label.setTextFill(Color.web("#333333"));
        
        labelBox.getChildren().addAll(iconLabel, label);
        box.getChildren().add(labelBox);
        
        return box;
    }

    private void styleTextField(TextInputControl field) {
        field.setPrefHeight(42);
        field.setFont(Font.font("Arial", 13));
        field.setStyle(
            "-fx-background-color: #f5f5f5;" +
            "-fx-border-color: #e0e0e0;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10;" +
            "-fx-border-width: 1.5;"
        );
        
        // Focus effect
        field.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                field.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-border-color: #667eea;" +
                    "-fx-border-radius: 8;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 10;" +
                    "-fx-border-width: 2;"
                );
            } else {
                field.setStyle(
                    "-fx-background-color: #f5f5f5;" +
                    "-fx-border-color: #e0e0e0;" +
                    "-fx-border-radius: 8;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 10;" +
                    "-fx-border-width: 1.5;"
                );
            }
        });
    }

    private VBox createRoleInfoBox() {
        VBox roleBox = new VBox(8);
        roleBox.setAlignment(Pos.CENTER);
        roleBox.setPadding(new Insets(10, 0, 0, 0));
        
        return roleBox;
    }

    private void togglePasswordVisibility() {
        if (showPasswordCheckbox.isSelected()) {
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
        } else {
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
        }
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("⚠️ Please enter username and password", MessageType.ERROR);
            shakeAnimation(messageLabel);
            return;
        }

        // Show loading state
        setLoadingState(true);

        // Simulate async login (in real app, use Task)
        new Thread(() -> {
            try {
                Thread.sleep(500); // Simulate network delay
                
                User user = authService.login(username, password);
                
                javafx.application.Platform.runLater(() -> {
                    setLoadingState(false);
                    
                    if (user != null) {
                        // Save credentials if Remember Me is checked
                        if (rememberMeCheckbox.isSelected()) {
                            saveCredentials(username);
                        } else {
                            clearSavedCredentials();
                        }
                        
                        showMessage("✓ Login successful! Redirecting...", MessageType.SUCCESS);
                        
                        // Delay before opening dashboard
                        new Thread(() -> {
                            try {
                                Thread.sleep(800);
                                javafx.application.Platform.runLater(() -> openDashboard(user));
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }).start();
                        
                    } else {
                        showMessage("✗ Invalid username or password", MessageType.ERROR);
                        shakeAnimation(messageLabel);
                    }
                });
                
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    setLoadingState(false);
                    showMessage("✗ Error: " + ex.getMessage(), MessageType.ERROR);
                });
                ex.printStackTrace();
            }
        }).start();
    }

    private void openDashboard(User user) {
        Stage dashboardStage = new Stage();
        
        // Role-based dashboard routing with visual feedback
        String role = user.getRole();
        
        if (role.equals(Constants.ROLE_ADMIN) || role.equals("ADMIN")) {
            System.out.println("🔑 Opening ADMIN Dashboard for: " + user.getUsername());
            AdminDashboard adminDashboard = new AdminDashboard(dashboardStage, user);
            adminDashboard.show();
        } else if (role.equals(Constants.ROLE_AGENT) || role.equals("AGENT")) {
            System.out.println("🔑 Opening AGENT Dashboard for: " + user.getUsername());
            new AgentDashboard(dashboardStage, user).show();
        } else if (role.equals(Constants.ROLE_USER) || role.equals("USER")) {
            System.out.println("🔑 Opening USER Dashboard for: " + user.getUsername());
            new UserDashboard(dashboardStage, user).show();
        } else {
            System.err.println("⚠️ Unknown role: " + role);
            showMessage("✗ Invalid user role", MessageType.ERROR);
            return;
        }
        
        stage.close();
    }

    private void showRegisterDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Register New User");
        dialog.setHeaderText("Create a new account");

        ButtonType registerButtonType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField regUsername = new TextField();
        regUsername.setPromptText("Username");
        PasswordField regPassword = new PasswordField();
        regPassword.setPromptText("Password");
        PasswordField regConfirmPassword = new PasswordField();
        regConfirmPassword.setPromptText("Confirm Password");
        TextField regEmail = new TextField();
        regEmail.setPromptText("Email");
        TextField regFullName = new TextField();
        regFullName.setPromptText("Full Name");

        // Add validation labels
        Label usernameValidation = new Label();
        usernameValidation.setTextFill(Color.RED);
        usernameValidation.setFont(Font.font("Arial", 10));
        
        Label passwordValidation = new Label();
        passwordValidation.setTextFill(Color.RED);
        passwordValidation.setFont(Font.font("Arial", 10));

        grid.add(new Label("Username:"), 0, 0);
        grid.add(regUsername, 1, 0);
        grid.add(usernameValidation, 1, 1);
        
        grid.add(new Label("Password:"), 0, 2);
        grid.add(regPassword, 1, 2);
        
        grid.add(new Label("Confirm Password:"), 0, 3);
        grid.add(regConfirmPassword, 1, 3);
        grid.add(passwordValidation, 1, 4);
        
        grid.add(new Label("Email:"), 0, 5);
        grid.add(regEmail, 1, 5);
        
        grid.add(new Label("Full Name:"), 0, 6);
        grid.add(regFullName, 1, 6);

        // Real-time validation
        regUsername.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() < 3) {
                usernameValidation.setText("⚠️ Username must be at least 3 characters");
            } else {
                usernameValidation.setText("");
            }
        });

        regConfirmPassword.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.equals(regPassword.getText())) {
                passwordValidation.setText("⚠️ Passwords do not match");
            } else {
                passwordValidation.setText("");
            }
        });

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                try {
                    // Validate fields
                    if (regUsername.getText().trim().length() < 3) {
                        showMessage("⚠️ Username must be at least 3 characters", MessageType.ERROR);
                        return null;
                    }
                    
                    if (!regPassword.getText().equals(regConfirmPassword.getText())) {
                        showMessage("⚠️ Passwords do not match!", MessageType.ERROR);
                        return null;
                    }
                    
                    if (regPassword.getText().length() < 6) {
                        showMessage("⚠️ Password must be at least 6 characters", MessageType.ERROR);
                        return null;
                    }

                    boolean success = authService.register(
                        regUsername.getText().trim(),
                        regPassword.getText(),
                        regEmail.getText().trim(),
                        regFullName.getText().trim(),
                        Constants.ROLE_USER
                    );

                    if (success) {
                        showMessage("✓ Registration successful! Please login.", MessageType.SUCCESS);
                    } else {
                        showMessage("✗ Registration failed! Username or email may already exist.", MessageType.ERROR);
                    }
                } catch (Exception e) {
                    showMessage("✗ Registration error: " + e.getMessage(), MessageType.ERROR);
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showForgotPasswordDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Forgot Password");
        alert.setHeaderText("Password Recovery");
        alert.setContentText(
            "Please contact your system administrator to reset your password.\n\n" +
            "Email: admin@helpdesk.com"
        );
        alert.showAndWait();
    }

    private void showMessage(String message, MessageType type) {
        messageLabel.setText(message);
        
        switch (type) {
            case SUCCESS:
                messageLabel.setTextFill(Color.web("#27ae60"));
                break;
            case ERROR:
                messageLabel.setTextFill(Color.web("#e74c3c"));
                break;
            case INFO:
                messageLabel.setTextFill(Color.web("#3498db"));
                break;
        }
        
        messageLabel.setVisible(true);
        
        // Fade in animation
        FadeTransition fade = new FadeTransition(Duration.millis(300), messageLabel);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void setLoadingState(boolean loading) {
        loginButton.setDisable(loading);
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
        passwordVisibleField.setDisable(loading);
        progressIndicator.setVisible(loading);
        
        if (loading) {
            loginButton.setText("");
        } else {
            loginButton.setText("Login");
        }
    }

    private void playEntranceAnimation(VBox root) {
        root.setOpacity(0);
        root.setTranslateY(20);
        
        FadeTransition fade = new FadeTransition(Duration.millis(600), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        
        TranslateTransition translate = new TranslateTransition(Duration.millis(600), root);
        translate.setFromY(20);
        translate.setToY(0);
        
        fade.play();
        translate.play();
    }

    private void shakeAnimation(javafx.scene.Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }

    // Remember Me functionality
    private void saveCredentials(String username) {
        prefs.put(PREF_USERNAME, username);
        prefs.putBoolean(PREF_REMEMBER, true);
    }

    private void clearSavedCredentials() {
        prefs.remove(PREF_USERNAME);
        prefs.putBoolean(PREF_REMEMBER, false);
    }

    private void loadSavedCredentials() {
        boolean rememberMe = prefs.getBoolean(PREF_REMEMBER, false);
        if (rememberMe) {
            String savedUsername = prefs.get(PREF_USERNAME, "");
            usernameField.setText(savedUsername);
            rememberMeCheckbox.setSelected(true);
        }
    }

    private enum MessageType {
        SUCCESS, ERROR, INFO
    }
}