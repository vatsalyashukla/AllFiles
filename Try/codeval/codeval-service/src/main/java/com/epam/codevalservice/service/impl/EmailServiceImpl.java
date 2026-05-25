package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.event.PasswordResetTokenCreatedEvent;
import com.epam.codevalservice.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String resetBaseUrl;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            @Value("${app.password-reset.from-email}") String fromEmail,
            @Value("${app.password-reset.base-url}") String resetBaseUrl) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.resetBaseUrl = resetBaseUrl;
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        String resetLink = resetBaseUrl + "/reset-password?token=" + resetToken;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("CodEval — Password Reset Request");
        message.setText(
                "Hello,\n\n"
                + "You have requested to reset your password for your CodEval account.\n\n"
                + "Click the link below to reset your password:\n"
                + resetLink + "\n\n"
                + "This link will expire in 15 minutes.\n\n"
                + "If you did not request this, please ignore this email.\n\n"
                + "— CodEval Team"
        );

        try {
            mailSender.send(message);
            logger.info("Password reset email sent to {}", toEmail);
        } catch (MailException ex) {
            logger.error("Failed to send password reset email to {}: {}", toEmail, ex.getMessage());
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void onPasswordResetTokenCreated(PasswordResetTokenCreatedEvent event) {
        sendPasswordResetEmail(event.email(), event.token());
    }
}
