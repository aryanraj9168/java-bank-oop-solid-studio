package com.bank.abstraction;

/**
 * Concrete {@link NotificationService} delivering notifications via email.
 */
public class EmailNotificationService implements NotificationService {

    @Override
    public void send(String message) {
        System.out.println("  [EMAIL] " + message);
    }

    @Override
    public String getChannelName() {
        return "Email";
    }
}
