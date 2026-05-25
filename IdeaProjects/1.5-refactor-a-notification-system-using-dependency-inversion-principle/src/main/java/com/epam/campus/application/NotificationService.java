package com.epam.campus.application;

/**
 * This is a service class it acts as a medium between the
 * EntryPoint and the implementations of the `NotificationSender` interface.
 */
public class NotificationService {
    private NotificationSender notificationSender;

    public NotificationService(NotificationSender notificationSender) {
        setNotificationSender(notificationSender);
    }

    public NotificationSender getNotificationSender() {
        return notificationSender;
    }

    public void setNotificationSender(NotificationSender notificationSender) {
        if (notificationSender == null)
            throw new NullPointerException("NotificationSender object is null");
        this.notificationSender = notificationSender;
    }

    public String sendNotification() {
        return notificationSender.sendNotification();
    }
}
