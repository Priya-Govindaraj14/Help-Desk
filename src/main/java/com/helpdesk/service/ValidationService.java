package com.helpdesk.service;

import static com.helpdesk.util.ValidationConstants.EMAIL_PATTERN;
import static com.helpdesk.util.ValidationConstants.MAX_DESCRIPTION_LENGTH;
import static com.helpdesk.util.ValidationConstants.MAX_PASSWORD_LENGTH;
import static com.helpdesk.util.ValidationConstants.MAX_TITLE_LENGTH;
import static com.helpdesk.util.ValidationConstants.MAX_USERNAME_LENGTH;
import static com.helpdesk.util.ValidationConstants.MIN_DESCRIPTION_LENGTH;
import static com.helpdesk.util.ValidationConstants.MIN_PASSWORD_LENGTH;
import static com.helpdesk.util.ValidationConstants.MIN_TITLE_LENGTH;
import static com.helpdesk.util.ValidationConstants.MIN_USERNAME_LENGTH;

public class ValidationService {
    
    // Validate username
    public ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return new ValidationResult(false, "Username cannot be empty");
        }
        
        username = username.trim();
        
        if (username.length() < MIN_USERNAME_LENGTH) {
            return new ValidationResult(false, "Username must be at least " + MIN_USERNAME_LENGTH + " characters");
        }
        
        if (username.length() > MAX_USERNAME_LENGTH) {
            return new ValidationResult(false, "Username must not exceed " + MAX_USERNAME_LENGTH + " characters");
        }
        
        if (!username.matches("^[a-zA-Z0-9_-]+$")) {
            return new ValidationResult(false, "Username can only contain letters, numbers, underscores, and hyphens");
        }
        
        return new ValidationResult(true, "Valid username");
    }
    
    // Validate password
    public ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return new ValidationResult(false, "Password cannot be empty");
        }
        
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return new ValidationResult(false, "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return new ValidationResult(false, "Password must not exceed " + MAX_PASSWORD_LENGTH + " characters");
        }
        
        // Check for at least one letter and one number
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        
        if (!hasLetter || !hasDigit) {
            return new ValidationResult(false, "Password must contain at least one letter and one number");
        }
        
        return new ValidationResult(true, "Valid password");
    }
    
    // Validate email
    public ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return new ValidationResult(false, "Email cannot be empty");
        }
        
        email = email.trim();
        
        if (!email.matches(EMAIL_PATTERN)) {
            return new ValidationResult(false, "Invalid email format");
        }
        
        return new ValidationResult(true, "Valid email");
    }
    
    // Validate ticket title
    public ValidationResult validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return new ValidationResult(false, "Title cannot be empty");
        }
        
        title = title.trim();
        
        if (title.length() < MIN_TITLE_LENGTH) {
            return new ValidationResult(false, "Title must be at least " + MIN_TITLE_LENGTH + " characters");
        }
        
        if (title.length() > MAX_TITLE_LENGTH) {
            return new ValidationResult(false, "Title must not exceed " + MAX_TITLE_LENGTH + " characters");
        }
        
        return new ValidationResult(true, "Valid title");
    }
    
    // Validate ticket description
    public ValidationResult validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return new ValidationResult(false, "Description cannot be empty");
        }
        
        description = description.trim();
        
        if (description.length() < MIN_DESCRIPTION_LENGTH) {
            return new ValidationResult(false, "Description must be at least " + MIN_DESCRIPTION_LENGTH + " characters");
        }
        
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            return new ValidationResult(false, "Description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
        
        return new ValidationResult(true, "Valid description");
    }
    
    // Validate full name
    public ValidationResult validateFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return new ValidationResult(false, "Full name cannot be empty");
        }
        
        fullName = fullName.trim();
        
        if (fullName.length() < MIN_USERNAME_LENGTH) {
            return new ValidationResult(false, "Full name must be at least " + MIN_USERNAME_LENGTH + " characters");
        }
        
        if (fullName.length() > MAX_USERNAME_LENGTH) {
            return new ValidationResult(false, "Full name must not exceed " + MAX_USERNAME_LENGTH + " characters");
        }
        
        if (!fullName.matches("^[a-zA-Z ]+$")) {
            return new ValidationResult(false, "Full name can only contain letters and spaces");
        }
        
        return new ValidationResult(true, "Valid full name");
    }
    
    // Validate password match
    public ValidationResult validatePasswordMatch(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            return new ValidationResult(false, "Passwords do not match");
        }
        
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return new ValidationResult(false, "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        
        return new ValidationResult(true, "Passwords match");
    }
    
    // Inner class for validation results
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        
        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getMessage() {
            return message;
        }
    }
}