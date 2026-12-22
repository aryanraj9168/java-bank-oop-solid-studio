package com.bank.abstraction;

/**
 * Abstraction for outbound customer notifications.
 *
 * <p>Demonstrates interface {@code default} and {@code static} utility methods alongside
 * abstract contract methods.
 */
public interface NotificationService {

    void send(String message);

    String getChannelName();

    /** Default method built on top of {@link #send(String)} for consistent alert formatting. */
    default void sendFormattedAlert(String recipient, String title, String details) {
        String masked = maskEmail(recipient);
        send("[" + title.toUpperCase() + "] To " + masked + " -> " + details);
    }

    /** Static interface helper to mask email addresses before logging/display. */
    static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 2) {
            return "*" + email.substring(atIndex);
        }
        return email.substring(0, 2) + "***" + email.substring(atIndex);
    }
}
