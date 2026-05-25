package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.event.PasswordResetTokenCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmailServiceImpl unit tests")
class EmailServiceImplTest {

    private static final String FROM_EMAIL = "noreply@epam.com";
    private static final String BASE_URL = "http://localhost:3000";
    private static final String TO_EMAIL = "user@epam.com";
    private static final String RESET_TOKEN = "test-reset-token-abc123";

    @Mock
    private JavaMailSender mailSender;

    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailServiceImpl(mailSender, FROM_EMAIL, BASE_URL);
    }

    @Test
    @DisplayName("sendPasswordResetEmail sends email with correct parameters")
    void sendPasswordResetEmail_validInput_sendsEmail() {
        emailService.sendPasswordResetEmail(TO_EMAIL, RESET_TOKEN);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals(FROM_EMAIL, message.getFrom());
        assertNotNull(message.getTo());
        assertEquals(TO_EMAIL, message.getTo()[0]);
        assertEquals("CodEval — Password Reset Request", message.getSubject());
        assertNotNull(message.getText());
        assertTrue(message.getText().contains(BASE_URL + "/reset-password?token=" + RESET_TOKEN));
    }

    @Test
    @DisplayName("sendPasswordResetEmail contains 15-minute expiry notice in body")
    void sendPasswordResetEmail_emailBody_containsExpiryNotice() {
        emailService.sendPasswordResetEmail(TO_EMAIL, RESET_TOKEN);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        assertTrue(captor.getValue().getText().contains("15 minutes"));
    }

    @Test
    @DisplayName("sendPasswordResetEmail handles MailException without throwing")
    void sendPasswordResetEmail_mailException_doesNotThrow() {
        doThrow(new MailSendException("SMTP error"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        // Should not throw — exception is caught and logged
        emailService.sendPasswordResetEmail(TO_EMAIL, RESET_TOKEN);

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    // ====================== onPasswordResetTokenCreated tests ======================

    @Test
    @DisplayName("onPasswordResetTokenCreated delegates to sendPasswordResetEmail with event data")
    void onPasswordResetTokenCreated_validEvent_delegatesToSendEmail() {
        PasswordResetTokenCreatedEvent event = new PasswordResetTokenCreatedEvent(TO_EMAIL, RESET_TOKEN);

        emailService.onPasswordResetTokenCreated(event);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals(FROM_EMAIL, message.getFrom());
        assertNotNull(message.getTo());
        assertEquals(TO_EMAIL, message.getTo()[0]);
        assertTrue(message.getText().contains(RESET_TOKEN));
    }
}
