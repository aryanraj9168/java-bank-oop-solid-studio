package com.bank.abstraction;

/**
 * Concrete {@link NotificationService} delivering notifications via SMS.
 */
public class SmsNotificationService implements NotificationService {

    @Override
    public void send(String message) {
        System.out.println("  [SMS]   " + message);
    }

    @Override
    public String getChannelName() {
        return "SMS";
    }
}
