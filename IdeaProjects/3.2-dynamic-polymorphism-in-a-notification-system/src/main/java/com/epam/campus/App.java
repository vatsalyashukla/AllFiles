package com.epam.campus;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {

        System.out.println("Hello World!");
        //Demonstration
        //when the notification is sent from email
        Notification notification=new EmailNotification();
        notification.sendNotification();
        //when the notification is sent from push
        notification=new PushNotification();
        notification.sendNotification();
        //when the notification is sent from SMS
        notification=new SMSNotification();
        notification.sendNotification();

    }
}
