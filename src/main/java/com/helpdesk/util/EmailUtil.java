package com.helpdesk.util;

import java.util.regex.Pattern;

public class EmailUtil {
    
    private static final String EMAIL_REGEX = 
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" +
        "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    /**
     * Validates if the given email is in correct format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Simulates sending an email (placeholder for actual email implementation)
     */
    public static boolean sendEmail(String to, String subject, String body) {
        if (!isValidEmail(to)) {
            System.err.println("Invalid email address: " + to);
            return false;
        }
        
        // TODO: Implement actual email sending logic using JavaMail API
        System.out.println("=== EMAIL SENT ===");
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + body);
        System.out.println("==================");
        
        return true;
    }

    /**
     * Send ticket creation notification
     */
    public static void sendTicketCreationEmail(String userEmail, int ticketId, String title) {
        String subject = "Ticket Created - #" + ticketId;
        String body = "Your ticket has been created successfully.\n\n" +
                     "Ticket ID: " + ticketId + "\n" +
                     "Title: " + title + "\n\n" +
                     "We will review your ticket and assign it to an agent shortly.\n\n" +
                     "Thank you for contacting us!";
        sendEmail(userEmail, subject, body);
    }

    /**
     * Send ticket assignment notification
     */
    public static void sendTicketAssignmentEmail(String agentEmail, int ticketId, String title) {
        String subject = "New Ticket Assigned - #" + ticketId;
        String body = "A new ticket has been assigned to you.\n\n" +
                     "Ticket ID: " + ticketId + "\n" +
                     "Title: " + title + "\n\n" +
                     "Please review and respond to the ticket as soon as possible.";
        sendEmail(agentEmail, subject, body);
    }

    /**
     * Send ticket status update notification
     */
    public static void sendStatusUpdateEmail(String userEmail, int ticketId, String oldStatus, String newStatus) {
        String subject = "Ticket Status Updated - #" + ticketId;
        String body = "Your ticket status has been updated.\n\n" +
                     "Ticket ID: " + ticketId + "\n" +
                     "Previous Status: " + oldStatus + "\n" +
                     "New Status: " + newStatus + "\n\n" +
                     "Thank you for your patience!";
        sendEmail(userEmail, subject, body);
    }

    /**
     * Send ticket resolution notification
     */
    public static void sendTicketResolvedEmail(String userEmail, int ticketId, String title) {
        String subject = "Ticket Resolved - #" + ticketId;
        String body = "Your ticket has been resolved.\n\n" +
                     "Ticket ID: " + ticketId + "\n" +
                     "Title: " + title + "\n\n" +
                     "If you are satisfied with the resolution, no further action is needed.\n" +
                     "If you need additional assistance, please reopen the ticket.\n\n" +
                     "Thank you!";
        sendEmail(userEmail, subject, body);
    }

    private EmailUtil() {
        // Private constructor to prevent instantiation
    }
}