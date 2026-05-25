package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.event.PasswordResetTokenCreatedEvent;
import com.epam.codevalservice.model.PasswordResetToken;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.repository.PasswordResetTokenRepository;
import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.PasswordRecoveryService;
import com.epam.codevalservice.validator.EmailValidator;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordRecoveryServiceImpl implements PasswordRecoveryService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordRecoveryServiceImpl.class);
    private static final String GENERIC_FORGOT_MESSAGE = "If the email is registered, a password reset link has been sent.";
    private static final String PASSWORD_RESET_LINK_SENT = "Password reset link has been sent to your email.";
    private static final String INVALID_TOKEN_MESSAGE = "Invalid or expired reset token";
    private static final int TOKEN_EXPIRY_MINUTES = 15;
    private static final int TOKEN_BYTE_LENGTH = 32;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailValidator emailValidator;
    private final ApplicationEventPublisher eventPublisher;
    private final SecureRandom secureRandom;

    public PasswordRecoveryServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailValidator emailValidator,
            ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailValidator = emailValidator;
        this.eventPublisher = eventPublisher;
        this.secureRandom = new SecureRandom();
    }

    @Override
    @Transactional
    public String forgotPassword(String email) {
        String normalizedEmail = emailValidator.normalizeAndValidate(email);

        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (userOpt.isEmpty()) {
            logger.debug("Forgot-password requested for non-existent email");
            return GENERIC_FORGOT_MESSAGE;
        }

        User user = userOpt.get();

        List<PasswordResetToken> existingTokens = tokenRepository.findByUserAndUsedFalse(user);
        for (PasswordResetToken existing : existingTokens) {
            existing.setUsed(true);
        }
        tokenRepository.saveAll(existingTokens);

        String token = generateSecureToken();
        Instant expiryDate = Instant.now().plus(TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES);

        PasswordResetToken resetToken = new PasswordResetToken(token, user, expiryDate);
        tokenRepository.save(resetToken);

        eventPublisher.publishEvent(new PasswordResetTokenCreatedEvent(user.getEmail(), token));

        logger.info("Password reset token generated for user id={}", user.getId());

        return PASSWORD_RESET_LINK_SENT;
    }

    @Override
    @Transactional
    public String resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException(INVALID_TOKEN_MESSAGE));

        if (resetToken.isUsed()) {
            throw new IllegalArgumentException(INVALID_TOKEN_MESSAGE);
        }

        if (resetToken.isExpired()) {
            throw new IllegalArgumentException(INVALID_TOKEN_MESSAGE);
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        logger.info("Password successfully reset for user id={}", user.getId());

        return "Password has been reset successfully.";
    }

    private String generateSecureToken() {
        byte[] tokenBytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }
}
