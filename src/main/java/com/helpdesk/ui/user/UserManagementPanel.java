package com.helpdesk.ui.user;

import com.helpdesk.model.User;
import com.helpdesk.service.UserService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class UserManagementPanel extends VBox {
	@SuppressWarnings("unused")
    private User currentUser;
    private UserService userService;
    private TableView<User> userTable;
    private ObservableList<User> userList;

    public UserManagementPanel(User currentUser) {
        this.currentUser = currentUser;
        this.userService = new UserService();
        this.userList = FXCollections.observableArrayList();
        
        setupUI();
        loadUsers();
    }

    private void setupUI() {
        setPadding(new Insets(20));
        setSpacing(15);

        // Header
        Label title = new Label("User Management");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Toolbar
        HBox toolbar = new HBox(10);
        Button addBtn = new Button("Add User");
        Button editBtn = new Button("Edit User");
        Button deleteBtn = new Button("Delete User");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> showAddUserDialog());
        editBtn.setOnAction(e -> editSelectedUser());
        deleteBtn.setOnAction(e -> deleteSelectedUser());
        refreshBtn.setOnAction(e -> loadUsers());

        toolbar.getChildren().addAll(addBtn, editBtn, deleteBtn, refreshBtn);

        // Table
        userTable = new TableView<>();
        setupTable();

        getChildren().addAll(title, toolbar, userTable);
    }
    @SuppressWarnings("unchecked")

    private void setupTable() {
        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("userId"));

        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        
        userTable.getColumns().addAll(idCol, usernameCol, nameCol, emailCol, roleCol);
        userTable.setItems(userList);
    }

    private void loadUsers() {
        try {
            userList.clear();
            userList.addAll(userService.getAllUsers());
        } catch (Exception e) {
            showError("Error loading users: " + e.getMessage());
        }
    }

    private void showAddUserDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Add New User");
        dialog.setHeaderText("Enter user details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField usernameField = new TextField();
        TextField passwordField = new TextField();
        TextField emailField = new TextField();
        TextField fullNameField = new TextField();
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("ADMIN", "AGENT", "USER");
        roleCombo.setValue("USER");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Full Name:"), 0, 3);
        grid.add(fullNameField, 1, 3);
        grid.add(new Label("Role:"), 0, 4);
        grid.add(roleCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                boolean success = userService.createUser(
                    usernameField.getText(),
                    passwordField.getText(),
                    emailField.getText(),
                    fullNameField.getText(),
                    roleCombo.getValue()
                );
                if (success) {
                    showSuccess("User created successfully!");
                    loadUsers();
                } else {
                    showError("Failed to create user!");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void editSelectedUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a user to edit!");
            return;
        }
        showError("Edit functionality not yet implemented!");
    }

    private void deleteSelectedUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a user to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete User");
        confirm.setContentText("Are you sure you want to delete user: " + selected.getUsername() + "?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (userService.deleteUser(selected.getUserId())) {
                    showSuccess("User deleted successfully!");
                    loadUsers();
                } else {
                    showError("Failed to delete user!");
                }
            }
        });
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }
}