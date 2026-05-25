package com.epam.codevalservice.repository;

import com.epam.codevalservice.model.PasswordResetToken;
import com.epam.codevalservice.model.User;
import com.epam.codevalservice.model.UserRole;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("PasswordResetTokenRepository integration tests")
class PasswordResetTokenRepositoryTest {

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    private User savedUser;

    @BeforeEach
    void setUp() {
        tokenRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setEmail("test@epam.com");
        user.setPasswordHash("hashedPassword123");
        user.setRole(UserRole.USER);
        savedUser = userRepository.save(user);
    }

    @Test
    @DisplayName("findByToken returns token when it exists")
    void findByToken_existingToken_returnsResult() {
        String tokenValue = "valid-token-abc123";
        Instant expiry = Instant.now().plus(15, ChronoUnit.MINUTES);
        PasswordResetToken resetToken = new PasswordResetToken(tokenValue, savedUser, expiry);
        tokenRepository.save(resetToken);

        Optional<PasswordResetToken> found = tokenRepository.findByToken(tokenValue);

        assertTrue(found.isPresent());
        assertEquals(tokenValue, found.get().getToken());
        assertEquals(savedUser.getId(), found.get().getUser().getId());
    }

    @Test
    @DisplayName("findByToken returns empty when token does not exist")
    void findByToken_nonExistentToken_returnsEmpty() {
        Optional<PasswordResetToken> found = tokenRepository.findByToken("non-existent-token");

        assertFalse(found.isPresent());
    }

    // ====================== findByUserAndUsedFalse tests ======================

    @Test
    @DisplayName("findByUserAndUsedFalse returns unused tokens for user")
    void findByUserAndUsedFalse_existingUnusedTokens_returnsResult() {
        Instant expiry = Instant.now().plus(15, ChronoUnit.MINUTES);
        PasswordResetToken token1 = new PasswordResetToken("token-unused-1", savedUser, expiry);
        PasswordResetToken token2 = new PasswordResetToken("token-unused-2", savedUser, expiry);
        tokenRepository.save(token1);
        tokenRepository.save(token2);

        List<PasswordResetToken> result = tokenRepository.findByUserAndUsedFalse(savedUser);

        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(PasswordResetToken::isUsed));
    }

    @Test
    @DisplayName("findByUserAndUsedFalse excludes used tokens")
    void findByUserAndUsedFalse_mixedTokens_returnsOnlyUnused() {
        Instant expiry = Instant.now().plus(15, ChronoUnit.MINUTES);
        PasswordResetToken unusedToken = new PasswordResetToken("token-unused", savedUser, expiry);
        PasswordResetToken usedToken = new PasswordResetToken("token-used", savedUser, expiry);
        usedToken.setUsed(true);
        tokenRepository.save(unusedToken);
        tokenRepository.save(usedToken);

        List<PasswordResetToken> result = tokenRepository.findByUserAndUsedFalse(savedUser);

        assertEquals(1, result.size());
        assertEquals("token-unused", result.get(0).getToken());
    }

    @Test
    @DisplayName("findByUserAndUsedFalse returns empty when no unused tokens exist")
    void findByUserAndUsedFalse_noUnusedTokens_returnsEmpty() {
        Instant expiry = Instant.now().plus(15, ChronoUnit.MINUTES);
        PasswordResetToken usedToken = new PasswordResetToken("token-used", savedUser, expiry);
        usedToken.setUsed(true);
        tokenRepository.save(usedToken);

        List<PasswordResetToken> result = tokenRepository.findByUserAndUsedFalse(savedUser);

        assertTrue(result.isEmpty());
    }
}
