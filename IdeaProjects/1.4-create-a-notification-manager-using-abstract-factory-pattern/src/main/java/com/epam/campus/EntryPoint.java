package com.epam.campus;

import com.epam.campus.application.EmailNotificationFactory;
import com.epam.campus.application.Notification;
import com.epam.campus.application.NotificationFactory;
import com.epam.campus.application.SMSNotificationFactory;

/**
 * This class is the entry point of the application
 * and is also responsible for the demonstration of the
 * working of application
 */
public class EntryPoint {
    public static void main(String[] args) {
        NotificationFactory notificationFactory = new SMSNotificationFactory();

        Notification notification = notificationFactory
                .createNotification("Hi, how are you doing", "Ash", "Ram");

        notification.sendNotification();



        notificationFactory = new EmailNotificationFactory();

        notification=notificationFactory
                .createNotification("Hi, how are you doing", "Ajay", "Dev");

        notification.sendNotification();
    }
}
