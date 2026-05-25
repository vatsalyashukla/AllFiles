package com.epam.campus.application;

public interface NotificationFactory  {
    Notification createNotification(String message, String sender, String receiver);
}
