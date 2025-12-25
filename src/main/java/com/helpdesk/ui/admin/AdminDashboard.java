package com.helpdesk.ui.admin;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.AgentService;
import com.helpdesk.service.AuthenticationService;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserService;
import com.helpdesk.util.PasswordUtil;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Modern AdminDashboard - Enhanced UI/UX with animations and gradients
 */
public class AdminDashboard extends BorderPane {

    private final User currentUser;
    private final UserService userService;
    private final AuthenticationService authService;
    private final TicketService ticketService;
    private final AgentService agentService;
    private final Stage stage;

    private final VBox sidebar;
    private final StackPane mainContent;

    public AdminDashboard(Stage stage, User currentUser) {
        this.stage = stage;
        this.currentUser = currentUser;
        this.userService = new UserService();
        this.authService = new AuthenticationService();
        this.ticketService = new TicketService();
        this.agentService = new AgentService();

        sidebar = new VBox(8);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(260);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #1e3c72, #2a5298); " +
                        "-fx-border-width: 0 1 0 0; -fx-border-color: #1a2f5a;");

        mainContent = new StackPane();
        mainContent.setPadding(new Insets(0));
        mainContent.setStyle("-fx-background-color: linear-gradient(to bottom, #f0f4f8, #e8ecf1);");

        HBox header = createHeader();
        addMenuItems(sidebar);
        loadDashboardPanel();

        this.setLeft(sidebar);
        this.setTop(header);
        this.setCenter(mainContent);
    }

    public void show() {
        javafx.scene.Scene scene = new javafx.scene.Scene(this, 1200, 720);
        stage.setScene(scene);
        stage.setTitle("Helpdesk - Admin Dashboard");
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.show();
    }

    // ===== HEADER =====
    private HBox createHeader() {
        HBox header = new HBox(12);
        header.setPadding(new Insets(16, 25, 16, 25));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 4);");

        Label title = new Label("🛡️ Admin Dashboard");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#1e3c72"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox userBox = new VBox(2);
        userBox.setAlignment(Pos.CENTER_RIGHT);
        Label userLabel = new Label(currentUser != null ? "👤 " + currentUser.getUsername() : "Unknown");
        userLabel.setStyle("-fx-text-fill: #1e3c72; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label roleLabel = new Label(currentUser != null ? "Administrator" : "");
        roleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");
        userBox.getChildren().addAll(userLabel, roleLabel);

        Button logoutBtn = createHeaderButton("🚪 Logout", "#e74c3c");
        logoutBtn.setOnAction(e -> {
            try {
                if (authService != null) authService.logout();
            } catch (Exception ex) {
                // ignore
            }
            showInfo("Logged out successfully");
            stage.close();
        });

        header.getChildren().addAll(title, spacer, userBox, logoutBtn);
        return header;
    }

    private Button createHeaderButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                    "-fx-font-size: 12px; -fx-padding: 8 16; -fx-background-radius: 6; " +
                    "-fx-cursor: hand; -fx-font-weight: bold;");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: derive(" + color + ", -15%); -fx-text-fill: white; " +
                        "-fx-font-size: 12px; -fx-padding: 8 16; -fx-background-radius: 6; " +
                        "-fx-cursor: hand; -fx-font-weight: bold;"));
        
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                        "-fx-font-size: 12px; -fx-padding: 8 16; -fx-background-radius: 6; " +
                        "-fx-cursor: hand; -fx-font-weight: bold;"));
        
        return btn;
    }

    // ===== SIDEBAR MENU =====
    protected void addMenuItems(VBox sidebar) {
        Button dashboardBtn = createModernMenuButton("Dashboard", "📊", true);
        Button allTicketsBtn = createModernMenuButton("All Tickets", "🎫", false);
        Button unassignedBtn = createModernMenuButton("Unassigned", "📥", false);
        Button usersBtn = createModernMenuButton("Users", "👥", false);
        Button reportsBtn = createModernMenuButton("Reports", "📈", false);

        dashboardBtn.setOnAction(e -> loadDashboardPanel());
        allTicketsBtn.setOnAction(e -> loadAllTicketsPanel());
        unassignedBtn.setOnAction(e -> loadUnassignedTicketsPanel());
        usersBtn.setOnAction(e -> loadUsersPanel());
        reportsBtn.setOnAction(e -> loadReportsPanel());

        VBox topBox = new VBox(6);
        topBox.setPadding(new Insets(15, 0, 25, 0));
        Label adminLabel = new Label("Welcome Back");
        adminLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        adminLabel.setStyle("-fx-text-fill: white;");
        Label adminSubtitle = new Label("System Management");
        adminSubtitle.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 12px;");
        topBox.getChildren().addAll(adminLabel, adminSubtitle);

        sidebar.getChildren().addAll(topBox, dashboardBtn, allTicketsBtn, unassignedBtn, usersBtn, reportsBtn);
    }

    private Button createModernMenuButton(String title, String icon, boolean isActive) {
        Button btn = new Button(icon + " " + title);
        btn.setPrefWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: " + (isActive ? "#00d4ff" : "rgba(255,255,255,0.1)") + "; " +
                    "-fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 12 16; " +
                    "-fx-background-radius: 8; -fx-font-weight: bold; -fx-cursor: hand;");

        btn.setOnMouseEntered(e -> {
            if (!isActive) {
                btn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; " +
                            "-fx-font-size: 13px; -fx-padding: 12 16; -fx-background-radius: 8; " +
                            "-fx-font-weight: bold; -fx-cursor: hand;");
            }
        });

        btn.setOnMouseExited(e -> {
            if (!isActive) {
                btn.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; " +
                            "-fx-font-size: 13px; -fx-padding: 12 16; -fx-background-radius: 8; " +
                            "-fx-font-weight: bold; -fx-cursor: hand;");
            }
        });

        return btn;
    }

    // ===== DASHBOARD PANEL =====
    private void loadDashboardPanel() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: linear-gradient(to bottom, #f0f4f8, #e8ecf1); " +
                           "-fx-background-color: linear-gradient(to bottom, #f0f4f8, #e8ecf1);");

        VBox dashboardPanel = new VBox(25);
        dashboardPanel.setPadding(new Insets(30));
        dashboardPanel.setStyle("-fx-background-color: transparent;");

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("📊 Dashboard Overview");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.web("#1e3c72"));

        Label subtitleLabel = new Label("System statistics and key performance indicators");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        HBox statsCards = new HBox(20);
        statsCards.setAlignment(Pos.CENTER);
        HBox.setHgrow(statsCards, Priority.ALWAYS);

        try {
            List<Ticket> allTickets = ticketService.getAllTickets();
            int totalTickets = allTickets.size();
            int openTickets = (int) allTickets.stream().filter(t -> "OPEN".equals(t.getStatus())).count();
            int inProgressTickets = (int) allTickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
            int resolvedTickets = (int) allTickets.stream().filter(t -> "RESOLVED".equals(t.getStatus())).count();

            UserService.UserStats userStats = userService.getUserStats();

            statsCards.getChildren().addAll(
                createModernStatCard("Total Tickets", String.valueOf(totalTickets), "🎫", "#3498db"),
                createModernStatCard("Open", String.valueOf(openTickets), "📥", "#e74c3c"),
                createModernStatCard("In Progress", String.valueOf(inProgressTickets), "⚙️", "#f39c12"),
                createModernStatCard("Resolved", String.valueOf(resolvedTickets), "✅", "#27ae60"),
                createModernStatCard("Total Users", String.valueOf(userStats.totalUsers), "👥", "#9b59b6")
            );
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error loading statistics");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");
            statsCards.getChildren().add(errorLabel);
        }

        VBox agentSection = createAgentWorkloadSection();
        VBox recentTicketsSection = createRecentTicketsSection();

        dashboardPanel.getChildren().addAll(titleBox, statsCards, agentSection, recentTicketsSection);
        scrollPane.setContent(dashboardPanel);
        switchPanel(scrollPane);
    }

    private VBox createModernStatCard(String title, String value, String icon, String color) {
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
        iconLabel.setFont(Font.font(32));

        StackPane iconStack = new StackPane(iconCircle, iconLabel);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        valueLabel.setTextFill(Color.web(color));

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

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

    private VBox createAgentWorkloadSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(25));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 8);");

        Label title = new Label("👥 Agent Workload Distribution");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1e3c72"));

        VBox agentList = new VBox(12);

        try {
            Map<User, AgentService.AgentWorkload> workloads = agentService.getAllAgentWorkloads();

            if (workloads.isEmpty()) {
                Label empty = new Label("No agents found.");
                empty.setStyle("-fx-text-fill: #7f8c8d;");
                agentList.getChildren().add(empty);
            } else {
                for (Map.Entry<User, AgentService.AgentWorkload> entry : workloads.entrySet()) {
                    agentList.getChildren().add(createModernAgentCard(entry.getKey(), entry.getValue()));
                }
            }
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error loading agent workloads");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");
            agentList.getChildren().add(errorLabel);
        }

        section.getChildren().addAll(title, agentList);
        return section;
    }

    private HBox createModernAgentCard(User agent, AgentService.AgentWorkload workload) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12;");

        Circle agentCircle = new Circle(20);
        agentCircle.setFill(Color.web("#667eea"));
        Label agentInitial = new Label(agent.getUsername().substring(0, 1).toUpperCase());
        agentInitial.setTextFill(Color.WHITE);
        agentInitial.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        StackPane agentStack = new StackPane(agentCircle, agentInitial);

        VBox info = new VBox(5);
        Label nameLabel = new Label(agent.getUsername());
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web("#1e3c72"));

        Label statsLabel = new Label(String.format(
            "Assigned: %d • Open: %d • In Progress: %d • Resolved: %d",
            workload.assignedTickets, workload.openTickets, workload.inProgressTickets, workload.resolvedTickets
        ));
        statsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        info.getChildren().addAll(nameLabel, statsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String workloadLevel = workload.assignedTickets < 5 ? "Low" : 
                              workload.assignedTickets < 10 ? "Medium" : "High";
        String workloadColor = workload.assignedTickets < 5 ? "#27ae60" : 
                              workload.assignedTickets < 10 ? "#f39c12" : "#e74c3c";

        Label workloadBadge = new Label(workloadLevel);
        workloadBadge.setPadding(new Insets(6, 14, 6, 14));
        workloadBadge.setStyle("-fx-background-color: " + workloadColor + "; -fx-text-fill: white; " +
                              "-fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        card.getChildren().addAll(agentStack, info, spacer, workloadBadge);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #e8ecf1; -fx-background-radius: 12; -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12;"));

        return card;
    }

    private VBox createRecentTicketsSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(25));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 8);");

        Label title = new Label("🎫 Recent Tickets");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1e3c72"));

        VBox ticketsList = new VBox(12);

        try {
            List<Ticket> allTickets = ticketService.getAllTickets();
            List<Ticket> recentTickets = allTickets.size() > 5 ? allTickets.subList(0, 5) : allTickets;

            if (recentTickets.isEmpty()) {
                Label empty = new Label("No tickets found.");
                empty.setStyle("-fx-text-fill: #7f8c8d;");
                ticketsList.getChildren().add(empty);
            } else {
                for (Ticket ticket : recentTickets) {
                    ticketsList.getChildren().add(createModernTicketCard(ticket));
                }
            }
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error loading tickets");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");
            ticketsList.getChildren().add(errorLabel);
        }

        section.getChildren().addAll(title, ticketsList);
        return section;
    }

    // ===== ALL TICKETS PANEL =====
    private void loadAllTicketsPanel() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: linear-gradient(to bottom, #f0f4f8, #e8ecf1);");

        VBox ticketsPanel = new VBox(25);
        ticketsPanel.setPadding(new Insets(30));
        ticketsPanel.setStyle("-fx-background-color: transparent;");

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("🎫 All Tickets");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.web("#1e3c72"));

        Label subtitleLabel = new Label("View and manage all support tickets in the system");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = createActionButton("🔄 Refresh", "#3498db");
        refreshBtn.setOnAction(e -> loadAllTicketsPanel());

        header.getChildren().addAll(titleBox, spacer, refreshBtn);

        VBox ticketsList = new VBox(12);

        try {
            List<Ticket> allTickets = ticketService.getAllTickets();

            if (allTickets.isEmpty()) {
                VBox emptyBox = createEmptyState("📭 No tickets found", "There are no tickets in the system yet.");
                ticketsList.getChildren().add(emptyBox);
            } else {
                for (Ticket ticket : allTickets) {
                    ticketsList.getChildren().add(createModernTicketCard(ticket));
                }
            }
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error loading tickets: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
            ticketsList.getChildren().add(errorLabel);
        }

        ticketsPanel.getChildren().addAll(header, ticketsList);
        scrollPane.setContent(ticketsPanel);
        switchPanel(scrollPane);
    }

    // ===== UNASSIGNED TICKETS PANEL =====
    private void loadUnassignedTicketsPanel() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: linear-gradient(to bottom, #f0f4f8, #e8ecf1);");

        VBox unassignedPanel = new VBox(25);
        unassignedPanel.setPadding(new Insets(30));
        unassignedPanel.setStyle("-fx-background-color: transparent;");

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("📥 Unassigned Tickets");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.web("#1e3c72"));

        Label subtitleLabel = new Label("Tickets waiting for agent assignment");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = createActionButton("🔄 Refresh", "#3498db");
        refreshBtn.setOnAction(e -> loadUnassignedTicketsPanel());

        header.getChildren().addAll(titleBox, spacer, refreshBtn);

        VBox ticketsList = new VBox(12);

        try {
            List<Ticket> unassignedTickets = ticketService.getUnassignedTickets();

            if (unassignedTickets.isEmpty()) {
                VBox emptyBox = createEmptyState("✅ All Assigned", "All tickets have been assigned to agents!");
                ticketsList.getChildren().add(emptyBox);
            } else {
                for (Ticket ticket : unassignedTickets) {
                    ticketsList.getChildren().add(createModernUnassignedCard(ticket));
                }
            }
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error loading unassigned tickets: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
            ticketsList.getChildren().add(errorLabel);
        }

        unassignedPanel.getChildren().addAll(header, ticketsList);
        scrollPane.setContent(unassignedPanel);
        switchPanel(scrollPane);
    }

    private HBox createModernUnassignedCard(Ticket ticket) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #fff8e1; -fx-background-radius: 12; " +
                     "-fx-border-color: #ffc107; -fx-border-width: 1; -fx-border-radius: 12;");

        Label iconLabel = new Label("⚠️");
        iconLabel.setFont(Font.font(24));

        VBox info = new VBox(5);
        Label titleLabel = new Label(ticket.getTitle() != null ? ticket.getTitle() : "No Title");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titleLabel.setTextFill(Color.web("#1e3c72"));

        String priorityText = ticket.getPriority() != null ? ticket.getPriority() : "MEDIUM";
        Label detailsLabel = new Label(String.format(
            "ID: #%d • Priority: %s • Status: %s",
            ticket.getTicketId(), priorityText, ticket.getStatus()
        ));
        detailsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        info.getChildren().addAll(titleLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button manualAssignBtn = createActionButton("👤 Assign", "#3498db");
        manualAssignBtn.setOnAction(e -> showManualAssignDialog(ticket));

        Button autoAssignBtn = createActionButton("⚡ Auto Assign", "#27ae60");
        autoAssignBtn.setOnAction(e -> {
            if (agentService.autoAssignTicket(ticket.getTicketId(), currentUser.getUserId())) {
                showSuccess("✓ Ticket auto-assigned successfully!");
                loadUnassignedTicketsPanel();
            } else {
                showError("❌ Failed to auto-assign ticket.");
            }
        });

        card.getChildren().addAll(iconLabel, info, spacer, manualAssignBtn, autoAssignBtn);
        return card;
    }

    // ===== USERS PANEL =====
    private void loadUsersPanel() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: linear-gradient(to bottom, #f0f4f8, #e8ecf1);");

        VBox usersPanel = new VBox(25);
        usersPanel.setPadding(new Insets(30));
        usersPanel.setStyle("-fx-background-color: transparent;");

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("👥 User Management");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.web("#1e3c72"));

        Label subtitleLabel = new Label("Manage system users and permissions");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addUserBtn = createActionButton("➕ Add User", "#27ae60");
        addUserBtn.setOnAction(e -> showAddUserDialog());

        Button refreshBtn = createActionButton("🔄 Refresh", "#3498db");
        refreshBtn.setOnAction(e -> loadUsersPanel());

        header.getChildren().addAll(titleBox, spacer, addUserBtn, refreshBtn);

        VBox usersList = new VBox(12);

        try {
            List<User> allUsers = userService.getAllUsers();

            if (allUsers.isEmpty()) {
                VBox emptyBox = createEmptyState("👥 No Users", "No users found in the system.");
                usersList.getChildren().add(emptyBox);
            } else {
                for (User user : allUsers) {
                    usersList.getChildren().add(createModernUserCard(user));
                }
            }
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error loading users: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
            usersList.getChildren().add(errorLabel);
        }

        usersPanel.getChildren().addAll(header, usersList);
        scrollPane.setContent(usersPanel);
        switchPanel(scrollPane);
    }

    private HBox createModernUserCard(User user) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);");

        String roleIcon = switch (user.getRole()) {
            case "ADMIN" -> "🔑";
            case "AGENT" -> "🎫";
            default -> "👤";
        };

        Circle roleCircle = new Circle(22);
        String circleColor = switch (user.getRole()) {
            case "ADMIN" -> "#e74c3c";
            case "AGENT" -> "#3498db";
            default -> "#95a5a6";
        };
        roleCircle.setFill(Color.web(circleColor));
        Label roleLabel = new Label(roleIcon);
        roleLabel.setFont(Font.font(18));
        StackPane roleStack = new StackPane(roleCircle, roleLabel);

        VBox info = new VBox(5);
        Label nameLabel = new Label(user.getUsername());
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.web("#1e3c72"));

        Label detailsLabel = new Label(String.format(
            "📧 %s",
            user.getEmail() != null ? user.getEmail() : "No email"
        ));
        detailsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        info.getChildren().addAll(nameLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label roleBadge = new Label(user.getRole());
        roleBadge.setPadding(new Insets(6, 14, 6, 14));
        roleBadge.setStyle("-fx-background-color: " + circleColor + "; -fx-text-fill: white; " +
                          "-fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button editBtn = createActionButton("✏️ Edit", "#f39c12");
        editBtn.setOnAction(e -> showEditUserDialog(user));

        Button deleteBtn = createActionButton("🗑️ Delete", "#e74c3c");
        deleteBtn.setOnAction(e -> showDeleteUserConfirmation(user));

        if (currentUser != null && currentUser.getUserId() == user.getUserId()) {
            deleteBtn.setDisable(true);
            deleteBtn.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: white; -fx-padding: 8 15; " +
                              "-fx-background-radius: 6; -fx-font-size: 12px;");
        }

        card.getChildren().addAll(roleStack, info, spacer, roleBadge, editBtn, deleteBtn);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12; " +
                                                  "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3); -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                                                 "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);"));

        return card;
    }

    // ===== REPORTS PANEL =====
    private void loadReportsPanel() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: linear-gradient(to bottom, #f0f4f8, #e8ecf1);");

        VBox reportsPanel = new VBox(25);
        reportsPanel.setPadding(new Insets(30));
        reportsPanel.setStyle("-fx-background-color: transparent;");

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label("📈 Reports & Analytics");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.web("#1e3c72"));

        Label subtitleLabel = new Label("System performance and detailed statistics");
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");

        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        VBox summarySection = new VBox(15);
        summarySection.setPadding(new Insets(25));
        summarySection.setStyle("-fx-background-color: white; -fx-background-radius: 16; " +
                               "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 8);");

        Label summaryTitle = new Label("System Summary");
        summaryTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        summaryTitle.setTextFill(Color.web("#1e3c72"));

        GridPane reportsList = new GridPane();
        reportsList.setHgap(20);
        reportsList.setVgap(15);

        try {
            List<Ticket> allTickets = ticketService.getAllTickets();
            UserService.UserStats userStats = userService.getUserStats();
            Map<User, AgentService.AgentWorkload> agentWorkloads = agentService.getAllAgentWorkloads();

            int totalTickets = allTickets.size();
            int openTickets = (int) allTickets.stream().filter(t -> "OPEN".equals(t.getStatus())).count();
            int inProgressTickets = (int) allTickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
            int resolvedTickets = (int) allTickets.stream().filter(t -> "RESOLVED".equals(t.getStatus())).count();
            int closedTickets = (int) allTickets.stream().filter(t -> "CLOSED".equals(t.getStatus())).count();

            reportsList.add(createReportCard("Total Tickets", String.valueOf(totalTickets), "🎫", "#3498db"), 0, 0);
            reportsList.add(createReportCard("Open", String.valueOf(openTickets), "📥", "#e74c3c"), 1, 0);
            reportsList.add(createReportCard("In Progress", String.valueOf(inProgressTickets), "⚙️", "#f39c12"), 2, 0);
            reportsList.add(createReportCard("Resolved", String.valueOf(resolvedTickets), "✅", "#27ae60"), 3, 0);
            reportsList.add(createReportCard("Total Users", String.valueOf(userStats.totalUsers), "👥", "#9b59b6"), 0, 1);
            reportsList.add(createReportCard("Admins", String.valueOf(userStats.adminCount), "🔑", "#e74c3c"), 1, 1);
            reportsList.add(createReportCard("Agents", String.valueOf(userStats.agentCount), "🎫", "#3498db"), 2, 1);
            reportsList.add(createReportCard("Customers", String.valueOf(userStats.userCount), "👤", "#27ae60"), 3, 1);

        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error generating reports");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");
            reportsList.add(errorLabel, 0, 0);
        }

        summarySection.getChildren().addAll(summaryTitle, reportsList);
        reportsPanel.getChildren().addAll(titleBox, summarySection);
        scrollPane.setContent(reportsPanel);
        switchPanel(scrollPane);
    }

    private VBox createReportCard(String label, String value, String icon, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);");

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(28));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(color));

        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

        card.getChildren().addAll(iconLabel, valueLabel, labelText);
        return card;
    }

    // ===== TICKET CARD =====
    private HBox createModernTicketCard(Ticket ticket) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);");

        Label iconLabel = new Label("🎫");
        iconLabel.setFont(Font.font(20));

        VBox info = new VBox(5);
        Label titleLabel = new Label(ticket.getTitle() != null ? ticket.getTitle() : "No Title");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titleLabel.setTextFill(Color.web("#1e3c72"));

        String priorityText = ticket.getPriority() != null ? ticket.getPriority() : "MEDIUM";
        Label detailsLabel = new Label(String.format(
            "ID: #%d • Priority: %s • Status: %s",
            ticket.getTicketId(), priorityText, ticket.getStatus()
        ));
        detailsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        info.getChildren().addAll(titleLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String statusColor = getStatusColor(ticket.getStatus());
        Label statusBadge = new Label(ticket.getStatus());
        statusBadge.setPadding(new Insets(6, 14, 6, 14));
        statusBadge.setStyle("-fx-background-color: " + statusColor + "; -fx-text-fill: white; " +
                            "-fx-background-radius: 12; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button viewBtn = createActionButton("👁️ View", "#3498db");
        viewBtn.setOnAction(e -> showTicketDetails(ticket));

        Button updateBtn = createActionButton("📝 Update", "#f39c12");
        updateBtn.setOnAction(e -> showUpdateStatusDialog(ticket));

        card.getChildren().addAll(iconLabel, info, spacer, statusBadge, viewBtn, updateBtn);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 12; " +
                                                  "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3); -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                                                 "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);"));

        return card;
    }

    private String getStatusColor(String status) {
        return switch (status) {
            case "OPEN" -> "#e74c3c";
            case "IN_PROGRESS" -> "#f39c12";
            case "RESOLVED" -> "#27ae60";
            case "CLOSED" -> "#95a5a6";
            default -> "#3498db";
        };
    }

    // ===== DIALOGS =====
    private void showManualAssignDialog(Ticket ticket) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Assign Ticket");
        dialog.setHeaderText("Assign ticket #" + ticket.getTicketId() + " to agent");

        ButtonType assignBtn = new ButtonType("Assign", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(assignBtn, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label label = new Label("Select an agent:");
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        ComboBox<User> agentCombo = new ComboBox<>();
        try {
            List<User> agents = userService.getUsersByRole("AGENT");
            agentCombo.getItems().addAll(agents);
            if (!agents.isEmpty()) {
                agentCombo.setValue(agents.get(0));
            }
        } catch (Exception e) {
            showError("Error loading agents: " + e.getMessage());
            return;
        }

        content.getChildren().addAll(label, agentCombo);
        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == assignBtn && agentCombo.getValue() != null) {
            try {
                boolean success = ticketService.assignTicket(
                    ticket.getTicketId(),
                    agentCombo.getValue().getUserId(),
                    currentUser.getUserId()
                );

                if (success) {
                    showSuccess("✓ Ticket assigned successfully!");
                    loadUnassignedTicketsPanel();
                } else {
                    showError("❌ Failed to assign ticket.");
                }
            } catch (Exception e) {
                showError("Error assigning ticket: " + e.getMessage());
            }
        }
    }

    private void showAddUserDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New User");
        dialog.setHeaderText("Create a new user account");

        ButtonType createBtn = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(250);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setPrefWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(250);

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("USER", "AGENT", "ADMIN");
        roleCombo.setValue("USER");
        roleCombo.setPrefWidth(250);

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Password:"), 0, 2);
        grid.add(passwordField, 1, 2);
        grid.add(new Label("Role:"), 0, 3);
        grid.add(roleCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == createBtn) {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String role = roleCombo.getValue();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError("All fields are required!");
                return;
            }

            try {
                if (userService.createUser(username, email, username, password, role)) {
                    showSuccess("✓ User created successfully!");
                    loadUsersPanel();
                } else {
                    showError("❌ Failed to create user. Username or email may already exist.");
                }
            } catch (Exception e) {
                showError("Error creating user: " + e.getMessage());
            }
        }
    }

    private void showEditUserDialog(User user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit User");
        dialog.setHeaderText("Edit user: " + user.getUsername());

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        TextField usernameField = new TextField(user.getUsername());
        usernameField.setPrefWidth(250);

        TextField emailField = new TextField(user.getEmail() != null ? user.getEmail() : "");
        emailField.setPrefWidth(250);

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("USER", "AGENT", "ADMIN");
        roleCombo.setValue(user.getRole());
        roleCombo.setPrefWidth(250);

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Leave empty to keep current password");
        newPasswordField.setPrefWidth(250);

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Role:"), 0, 2);
        grid.add(roleCombo, 1, 2);
        grid.add(new Label("New Password:"), 0, 3);
        grid.add(newPasswordField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == saveBtn) {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String role = roleCombo.getValue();
            String newPassword = newPasswordField.getText();

            if (username.isEmpty() || email.isEmpty()) {
                showError("Username and email are required!");
                return;
            }

            try {
                user.setUsername(username);
                user.setEmail(email);
                user.setRole(role);

                if (!newPassword.isEmpty()) {
                    user.setPasswordHash(PasswordUtil.hashPassword(newPassword));
                }

                if (userService.updateUser(user)) {
                    showSuccess("✓ User updated successfully!");
                    loadUsersPanel();
                } else {
                    showError("❌ Failed to update user.");
                }
            } catch (Exception e) {
                showError("Error updating user: " + e.getMessage());
            }
        }
    }

    private void showDeleteUserConfirmation(User user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete user: " + user.getUsername());
        alert.setContentText("Are you sure you want to delete this user? This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (userService.deleteUser(user.getUserId())) {
                    showSuccess("✓ User deleted successfully!");
                    loadUsersPanel();
                } else {
                    showError("❌ Failed to delete user.");
                }
            } catch (Exception e) {
                showError("Error deleting user: " + e.getMessage());
            }
        }
    }

    private void showUpdateStatusDialog(Ticket ticket) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Update Ticket Status");
        dialog.setHeaderText("Update Ticket #" + ticket.getTicketId());

        ButtonType updateBtn = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateBtn, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label label = new Label("Select new status:");
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
        statusCombo.setValue(ticket.getStatus());

        content.getChildren().addAll(label, statusCombo);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(btn -> btn == updateBtn ? statusCombo.getValue() : null);

        dialog.showAndWait().ifPresent(newStatus -> {
            try {
                ticketService.updateTicketStatus(ticket.getTicketId(), newStatus, currentUser.getUserId(), "Status updated by admin");
                showSuccess("✓ Ticket status updated successfully!");
                loadAllTicketsPanel();
            } catch (Exception e) {
                showError("Error updating status: " + e.getMessage());
            }
        });
    }

    private void showTicketDetails(Ticket ticket) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Ticket Details");
        dialog.setHeaderText("Ticket #" + ticket.getTicketId());

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(600);
        scrollPane.setPrefHeight(500);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");

        VBox titleSection = new VBox(5);
        Label titleHeader = new Label("Title");
        titleHeader.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titleHeader.setStyle("-fx-text-fill: #7f8c8d;");
        Label titleValue = new Label(ticket.getTitle() != null ? ticket.getTitle() : "No Title");
        titleValue.setFont(Font.font("Segoe UI", 16));
        titleValue.setWrapText(true);
        titleSection.getChildren().addAll(titleHeader, titleValue);

        VBox descSection = new VBox(5);
        Label descHeader = new Label("Description");
        descHeader.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        descHeader.setStyle("-fx-text-fill: #7f8c8d;");
        TextArea descValue = new TextArea(ticket.getDescription() != null ? ticket.getDescription() : "No description");
        descValue.setEditable(false);
        descValue.setWrapText(true);
        descValue.setPrefRowCount(5);
        descSection.getChildren().addAll(descHeader, descValue);

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(15);
        detailsGrid.setVgap(10);

        detailsGrid.add(createDetailLabel("Status:"), 0, 0);
        detailsGrid.add(createDetailValue(ticket.getStatus()), 1, 0);

        detailsGrid.add(createDetailLabel("Priority:"), 0, 1);
        detailsGrid.add(createDetailValue(ticket.getPriority() != null ? ticket.getPriority() : "MEDIUM"), 1, 1);

        detailsGrid.add(createDetailLabel("Created At:"), 0, 2);
        detailsGrid.add(createDetailValue(ticket.getCreatedAt() != null ? 
            ticket.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss")) : "N/A"), 1, 2);

        String assignedText = "Unassigned";
        if (ticket.getAgentId() != null) {
            try {
                User agent = userService.getUserById(ticket.getAgentId());
                if (agent != null) {
                    assignedText = agent.getUsername() + " (" + agent.getEmail() + ")";
                }
            } catch (Exception e) {
                assignedText = "Agent #" + ticket.getAgentId();
            }
        }
        detailsGrid.add(createDetailLabel("Assigned To:"), 0, 3);
        detailsGrid.add(createDetailValue(assignedText), 1, 3);

        content.getChildren().addAll(titleSection, new Separator(), descSection, new Separator(), detailsGrid);
        scrollPane.setContent(content);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }

    // ===== UTILITY METHODS =====
    private Button createActionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                    "-fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 12px;");
        
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: derive(" + color + ", -15%); -fx-text-fill: white; " +
                        "-fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 12px;"));
        
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                        "-fx-padding: 8 15; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 12px;"));
        
        return btn;
    }

    private VBox createEmptyState(String title, String subtitle) {
        VBox emptyBox = new VBox(15);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(40));
        emptyBox.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        Label emptyTitle = new Label(title);
        emptyTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        emptyTitle.setTextFill(Color.web("#1e3c72"));

        Label emptySubtitle = new Label(subtitle);
        emptySubtitle.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");

        emptyBox.getChildren().addAll(emptyTitle, emptySubtitle);
        return emptyBox;
    }

    private Label createDetailLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        label.setStyle("-fx-text-fill: #7f8c8d;");
        return label;
    }

    private Label createDetailValue(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", 13));
        label.setWrapText(true);
        label.setMaxWidth(400);
        return label;
    }

    protected void switchPanel(Node newPanel) {
        mainContent.getChildren().clear();
        mainContent.getChildren().add(newPanel);
    }

    protected void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    protected void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    protected void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}