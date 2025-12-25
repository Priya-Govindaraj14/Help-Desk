package com.helpdesk.model;

public enum Priority {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4);

    private final String displayName;
    private final int level;

    Priority(String displayName, int level) {
        this.displayName = displayName;
        this.level = level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getLevel() {
        return level;
    }
    
    // Add this method to convert from String
    public static Priority fromString(String priority) {
        if (priority == null) return MEDIUM;
        
        String normalized = priority.toUpperCase().replace(" ", "_");
        try {
            return Priority.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            // Try matching by display name
            for (Priority p : Priority.values()) {
                if (p.displayName.equalsIgnoreCase(priority)) {
                    return p;
                }
            }
            return MEDIUM; // default
        }
    }
}
