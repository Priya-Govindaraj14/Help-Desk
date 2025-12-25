package com.helpdesk.util;

public class Constants {
    // Status constants
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_CLOSED = "CLOSED";
    
    // Priority constants
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_URGENT = "URGENT";
    
    // Category constants
    public static final String CATEGORY_TECHNICAL = "Technical";
    public static final String CATEGORY_BILLING = "Billing";
    public static final String CATEGORY_ACCOUNT = "Account";
    public static final String CATEGORY_GENERAL = "General";
    public static final String CATEGORY_OTHER = "Other";
    
    // Role constants
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_AGENT = "AGENT";
    public static final String ROLE_USER = "USER";
    
    // Messages
    public static final String MSG_LOGIN_SUCCESS = "Login successful!";
    public static final String MSG_LOGIN_FAILED = "Invalid username or password";
    public static final String MSG_TICKET_CREATED = "Ticket created successfully!";
}
