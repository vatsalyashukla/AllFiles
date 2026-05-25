package com.epam.campus.application;

public class SMSNotificationFactory implements NotificationFactory {
    public Notification createNotification(String message, String sender, String receiver) {
        return new SMSNotification(message, sender, receiver);
    }
}
