package com.epam.campus.application;

public class EmailSender implements NotificationSender {
    private String message;

    public EmailSender(String message) {
        setMessage(message);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        if (message == null||message.trim().isEmpty())
            throw new IllegalArgumentException("Message in email is be empty");
        this.message = message;
    }

    @Override
    public String sendNotification() {
        return "Email notification : "+message;
    }
}
