package com.epam.campus.application;

public class SMSNotification implements Notification{
    private String message;
    private String sender;
    private String receiver;

    public SMSNotification(String message, String sender, String receiver) {
        setReceiver(receiver);
        setSender(sender);
        setMessage(message);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        if (message==null||message.trim().isEmpty()){
            throw new IllegalArgumentException("SMS cannot be empty");
        }
        this.message = message;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        if (sender==null||sender.trim().isEmpty()){
            throw new IllegalArgumentException("SMS Sender cannot be empty");
        }
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        if (receiver==null||receiver.trim().isEmpty()){
            throw new IllegalArgumentException("SMS Receiver cannot be empty");
        }
        this.receiver = receiver;
    }
    @Override
    public void sendNotification() {
        System.out.println("Sending SMS notification : "+message+" from : "+sender+" To : "+receiver);
    }
}
