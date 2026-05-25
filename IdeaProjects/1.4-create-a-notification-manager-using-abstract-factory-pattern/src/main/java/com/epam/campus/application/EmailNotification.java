package com.epam.campus.application;

public class EmailNotification implements Notification{
private String message;
private String sender;
private String receiver;
public EmailNotification(String message,String sender,String receiver) {
    setMessage(message);
    setSender(sender);
    setReceiver(receiver);
}

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
    if (message==null||message.trim().isEmpty()){
        throw new IllegalArgumentException("email cannot be empty");
    }
        this.message = message;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
    if (sender==null||sender.trim().isEmpty()){
        throw new IllegalArgumentException("Email Sender cannot be empty");
    }
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
    if (receiver==null||receiver.trim().isEmpty()){
        throw new IllegalArgumentException("Email Receiver cannot be empty");
    }
        this.receiver = receiver;
    }
    @Override
    public void sendNotification() {
        System.out.println("Sending email notification : "+message+" from : "+sender+" To : "+receiver);
    }
}
