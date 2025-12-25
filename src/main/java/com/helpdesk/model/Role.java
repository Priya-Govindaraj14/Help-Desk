package com.helpdesk.model;

public enum Role {
    ADMIN("Administrator"),
    AGENT("Support Agent"),
    USER("User");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String text) {
        for (Role role : Role.values()) {
            if (role.name().equalsIgnoreCase(text)) {
                return role;
            }
        }
        return USER; // Default
    }

    @Override
    public String toString() {
        return displayName;
    }
}