package com.epam.campus;
//Subclass of Notification
public class EmailNotification extends Notification {
    @Override
    public void sendNotification() {
        System.out.println("Email Notification");
    }
}
