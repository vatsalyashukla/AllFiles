package com.epam.campus;
//Subclass of Notification
public class SMSNotification extends Notification {
    @Override
    public void sendNotification() {
        System.out.println("SMS Notification");
    }
}
