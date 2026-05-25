package com.epam.campus.application;

public class EmailNotificationFactory implements NotificationFactory {
    public Notification createNotification(String message, String sender, String receiver) {
        return new EmailNotification(message,sender,receiver);
    }
}
