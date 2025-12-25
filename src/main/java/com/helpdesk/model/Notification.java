package com.helpdesk.model;

import java.time.LocalDateTime;

public class Notification {

    private Integer id;
    private Integer userId;
    private Integer ticketId;

    private String title;
    private String message;
    private String type;

    private boolean isRead;
    private LocalDateTime createdAt;

    public Notification() {}

    // ----------- ID -----------
    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    // ----------- USER ID -----------
    public Integer getUserId() {
        return userId;
    }
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    // ----------- TICKET ID -----------
    public Integer getTicketId() {
        return ticketId;
    }
    public void setTicketId(Integer ticketId) {
        this.ticketId = ticketId;
    }

    public boolean hasTicketLink() {
        return ticketId != null && ticketId > 0;
    }

    // ----------- TITLE -----------
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    // ----------- MESSAGE -----------
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }

    // ----------- TYPE -----------
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }

    // ----------- READ FLAG -----------
    public boolean isRead() {
        return isRead;
    }
    public void setRead(boolean read) {
        isRead = read;
    }

    // ----------- DATE -----------
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
