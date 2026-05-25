package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.event.PasswordResetTokenCreatedEvent;
import com.epam.codevalservice.model.PasswordResetToken;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserRole;
import com.epam.codevalservice.repository.PasswordResetTokenRepository;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.validator.EmailValidator;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PasswordRecoveryServiceImpl unit tests")
class PasswordRecoveryServiceImplTest {

    private static final String EMAIL = "test@epam.com";
    private static final String NORMALIZED_EMAIL = "test@epam.com";
    private static final String GENERIC_MESSAGE = "If the email is registered, a password reset link has been sent.";
    private static final String PASSWORD_RESET_LINK_SENT = "Password reset link has been sent to your email.";
    private static final String RESET_SUCCESS_MESSAGE = "Password has been reset successfully.";
    private static final String VALID_TOKEN = "valid-token-abc123";
    private static final String NEW_PASSWORD = "newPassword123";
    private static final String ENCODED_PASSWORD = "encodedNewPassword";
    private static final Long USER_ID = 1L;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailValidator emailValidator;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private PasswordRecoveryServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PasswordRecoveryServiceImpl(
                userRepository,
                tokenRepository,
                passwordEncoder,
                emailValidator,
                eventPublisher
        );
    }

    // ====================== forgotPassword tests ======================

    @Test
    @DisplayName("forgotPassword - valid email with existing user sends reset email")
    void forgotPassword_validInput_returnsExpected() {
        User user = createUser();
        when(emailValidator.normalizeAndValidate(EMAIL)).thenReturn(NORMALIZED_EMAIL);
        when(userRepository.findByEmailIgnoreCase(NORMALIZED_EMAIL)).thenReturn(Optional.of(user));
        when(tokenRepository.findByUserAndUsedFalse(user)).thenReturn(Collections.emptyList());
        when(tokenRepository.save(any(PasswordResetToken.class))).thenAnswer(inv -> inv.getArgument(0));

        String result = service.forgotPassword(EMAIL);

        assertEquals(PASSWORD_RESET_LINK_SENT, result);

        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        PasswordResetToken savedToken = tokenCaptor.getValue();
        assertNotNull(savedToken.getToken());
        assertEquals(user, savedToken.getUser());
        assertNotNull(savedToken.getExpiryDate());

        ArgumentCaptor<PasswordResetTokenCreatedEvent> eventCaptor = ArgumentCaptor.forClass(PasswordResetTokenCreatedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(EMAIL, eventCaptor.getValue().email());
        assertNotNull(eventCaptor.getValue().token());
    }

    @Test
    @DisplayName("forgotPassword - non-existent email returns generic message without sending email")
    void forgotPassword_entityNotFound_returnsGenericMessage() {
        when(emailValidator.normalizeAndValidate(EMAIL)).thenReturn(NORMALIZED_EMAIL);
        when(userRepository.findByEmailIgnoreCase(NORMALIZED_EMAIL)).thenReturn(Optional.empty());

        String result = service.forgotPassword(EMAIL);

        assertEquals(GENERIC_MESSAGE, result);
        verify(tokenRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("forgotPassword - invalid email throws exception from validator")
    void forgotPassword_invalidInput_throwsException() {
        when(emailValidator.normalizeAndValidate("invalid@gmail.com"))
                .thenThrow(new IllegalArgumentException("Only EPAM email addresses (@epam.com) are allowed"));

        assertThrows(IllegalArgumentException.class,
                () -> service.forgotPassword("invalid@gmail.com"));

        verify(userRepository, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    @DisplayName("forgotPassword - existing unused tokens are invalidated before creating new one")
    void forgotPassword_existingTokens_invalidatesOldTokens() {
        User user = createUser();
        PasswordResetToken oldToken1 = new PasswordResetToken("old-token-1", user,
                Instant.now().plus(10, ChronoUnit.MINUTES));
        PasswordResetToken oldToken2 = new PasswordResetToken("old-token-2", user,
                Instant.now().plus(5, ChronoUnit.MINUTES));
        List<PasswordResetToken> existingTokens = List.of(oldToken1, oldToken2);

        when(emailValidator.normalizeAndValidate(EMAIL)).thenReturn(NORMALIZED_EMAIL);
        when(userRepository.findByEmailIgnoreCase(NORMALIZED_EMAIL)).thenReturn(Optional.of(user));
        when(tokenRepository.findByUserAndUsedFalse(user)).thenReturn(existingTokens);
        when(tokenRepository.save(any(PasswordResetToken.class))).thenAnswer(inv -> inv.getArgument(0));

        String result = service.forgotPassword(EMAIL);

        assertEquals(PASSWORD_RESET_LINK_SENT, result);
        assertTrue(oldToken1.isUsed(), "Old token 1 should be marked as used");
        assertTrue(oldToken2.isUsed(), "Old token 2 should be marked as used");
        verify(tokenRepository).saveAll(existingTokens);
        verify(tokenRepository).save(any(PasswordResetToken.class));
        verify(eventPublisher).publishEvent(any(PasswordResetTokenCreatedEvent.class));
    }

    // ====================== resetPassword tests ======================

    @Test
    @DisplayName("resetPassword - valid token and password resets successfully")
    void resetPassword_validInput_returnsExpected() {
        User user = createUser();
        PasswordResetToken resetToken = new PasswordResetToken(
                VALID_TOKEN, user, Instant.now().plus(15, ChronoUnit.MINUTES));

        when(tokenRepository.findByToken(VALID_TOKEN)).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(tokenRepository.save(any(PasswordResetToken.class))).thenReturn(resetToken);

        String result = service.resetPassword(VALID_TOKEN, NEW_PASSWORD);

        assertEquals(RESET_SUCCESS_MESSAGE, result);
        assertEquals(ENCODED_PASSWORD, user.getPasswordHash());
        assertTrue(resetToken.isUsed());
        verify(userRepository).save(user);
        verify(tokenRepository).save(resetToken);
    }

    @Test
    @DisplayName("resetPassword - invalid token throws IllegalArgumentException")
    void resetPassword_invalidToken_throwsException() {
        when(tokenRepository.findByToken("invalid-token")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.resetPassword("invalid-token", NEW_PASSWORD));

        assertEquals("Invalid or expired reset token", ex.getMessage());
    }

    @Test
    @DisplayName("resetPassword - already used token throws IllegalArgumentException")
    void resetPassword_usedToken_throwsException() {
        User user = createUser();
        PasswordResetToken resetToken = new PasswordResetToken(
                VALID_TOKEN, user, Instant.now().plus(15, ChronoUnit.MINUTES));
        resetToken.setUsed(true);

        when(tokenRepository.findByToken(VALID_TOKEN)).thenReturn(Optional.of(resetToken));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.resetPassword(VALID_TOKEN, NEW_PASSWORD));

        assertEquals("Invalid or expired reset token", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("resetPassword - expired token throws IllegalArgumentException")
    void resetPassword_expiredToken_throwsException() {
        User user = createUser();
        PasswordResetToken resetToken = new PasswordResetToken(
                VALID_TOKEN, user, Instant.now().minus(1, ChronoUnit.MINUTES));

        when(tokenRepository.findByToken(VALID_TOKEN)).thenReturn(Optional.of(resetToken));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.resetPassword(VALID_TOKEN, NEW_PASSWORD));

        assertEquals("Invalid or expired reset token", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    // ====================== helpers ======================

    private User createUser() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setEmail(EMAIL);
        user.setPasswordHash("oldHash");
        user.setRole(UserRole.USER);
        return user;
    }
}
