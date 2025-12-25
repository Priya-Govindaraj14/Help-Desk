package com.helpdesk.ui.agent;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * TicketDetailsPanel – Simple UI wrapper that loads and displays a ticket.
 * Fully compatible with NotificationCenter clickable ticket opening.
 */
public class TicketDetailsPanel extends VBox {

    private Integer ticketId;

    // ✔ Required constructor (NotificationCenter calls this)
    public TicketDetailsPanel(Integer ticketId) {
        this.ticketId = ticketId;

        setPadding(new Insets(20));
        setSpacing(12);

        loadTicket();
    }

    // Load ticket information (can be connected to TicketService)
    private void loadTicket() {

        Label title = new Label("Ticket Details");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label idLabel = new Label("Ticket ID: " + ticketId);

        this.getChildren().addAll(title, idLabel);
    }

    // ✔ REQUIRED METHOD — NotificationCenter calls panel.show()
    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Ticket #" + ticketId);

        Scene scene = new Scene(this, 600, 400);
        stage.setScene(scene);
        stage.show();
    }
}
