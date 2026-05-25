package com.epam.campus.application;

public class SmsSender implements NotificationSender {
    private String message;

    public SmsSender(String message) {
        setMessage(message);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        if (message == null||message.trim().isEmpty())
            throw new IllegalArgumentException("message in SMS is be empty");
        this.message = message;
    }
    @Override
    public String sendNotification() {
        return "SMS notification : "+message;
    }
}
