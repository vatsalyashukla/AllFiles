package com.epam.codevalservice.service;

public interface EmailService {

    void sendPasswordResetEmail(String toEmail, String resetToken);
}
