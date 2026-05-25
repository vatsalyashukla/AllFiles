package com.epam.campus;


import com.epam.campus.application.EmailSender;
import com.epam.campus.application.NotificationSender;
import com.epam.campus.application.NotificationService;
import com.epam.campus.application.SmsSender;

/**
 * This is the entry point of the application,
 * and it demonstrates the working of the application
 */
public class EntryPoint {
    public static void main(String[] args) {
        //Demonstration

        NotificationSender notificationSender = new EmailSender("Hi, hope your doing great");

        NotificationService notificationService = new NotificationService(notificationSender);

        System.out.println(notificationService.sendNotification());

        notificationSender =new SmsSender("Hi, how are you ");

        notificationService.setNotificationSender(notificationSender);

        System.out.println(notificationService.sendNotification());

    }
}
