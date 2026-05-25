package com.epam.campus;
//Subclass of Notification
public class PushNotification extends Notification {
    @Override
    public void sendNotification() {
        System.out.println("Push Notification");
    }
}
