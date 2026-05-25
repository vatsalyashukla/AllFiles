package com.epam.codevalservice.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PasswordResetToken entity tests")
class PasswordResetTokenTest {

    private static final String TOKEN_VALUE = "test-token-abc123";

    @Test
    @DisplayName("No-arg constructor creates instance with defaults")
    void noArgConstructor_createsInstance_defaultValues() {
        PasswordResetToken token = new PasswordResetToken();

        assertNull(token.getId());
        assertNull(token.getToken());
        assertNull(token.getUser());
        assertNull(token.getExpiryDate());
        assertFalse(token.isUsed());
        assertNotNull(token.getCreatedAt());
    }

    @Test
    @DisplayName("Parameterized constructor sets fields correctly")
    void parameterizedConstructor_validArgs_setsFields() {
        User user = new User();
        user.setEmail("test@epam.com");
        Instant expiry = Instant.now().plus(15, ChronoUnit.MINUTES);

        PasswordResetToken token = new PasswordResetToken(TOKEN_VALUE, user, expiry);

        assertEquals(TOKEN_VALUE, token.getToken());
        assertEquals(user, token.getUser());
        assertEquals(expiry, token.getExpiryDate());
        assertFalse(token.isUsed());
        assertNotNull(token.getCreatedAt());
    }

    @Test
    @DisplayName("isExpired returns false when expiry is in the future")
    void isExpired_futureExpiry_returnsFalse() {
        PasswordResetToken token = new PasswordResetToken();
        token.setExpiryDate(Instant.now().plus(15, ChronoUnit.MINUTES));

        assertFalse(token.isExpired());
    }

    @Test
    @DisplayName("isExpired returns true when expiry is in the past")
    void isExpired_pastExpiry_returnsTrue() {
        PasswordResetToken token = new PasswordResetToken();
        token.setExpiryDate(Instant.now().minus(1, ChronoUnit.MINUTES));

        assertTrue(token.isExpired());
    }

    @Test
    @DisplayName("Setters and getters work correctly")
    void settersAndGetters_validValues_workCorrectly() {
        PasswordResetToken token = new PasswordResetToken();
        User user = new User();
        Instant expiry = Instant.now().plus(10, ChronoUnit.MINUTES);

        token.setToken(TOKEN_VALUE);
        token.setUser(user);
        token.setExpiryDate(expiry);
        token.setUsed(true);

        assertEquals(TOKEN_VALUE, token.getToken());
        assertEquals(user, token.getUser());
        assertEquals(expiry, token.getExpiryDate());
        assertTrue(token.isUsed());
    }
}
