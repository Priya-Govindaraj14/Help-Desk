package com.helpdesk.model;

public enum Status {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
    
    // Add this method to convert from String
    public static Status fromString(String status) {
        if (status == null) return OPEN;
        
        String normalized = status.toUpperCase().replace(" ", "_");
        try {
            return Status.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            // Try matching by display name
            for (Status s : Status.values()) {
                if (s.displayName.equalsIgnoreCase(status)) {
                    return s;
                }
            }
            return OPEN; // default
        }
    }
}
