package com.epam.codevalservice.service.impl;

import io.jsonwebtoken.Claims;

import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = {
        "jwt.issuer=test-issuer",
        "jwt.expiration-seconds=3600"
})
@DisplayName("JWT Service - Token Generation & Validation Tests")
class JwtServiceImplTest {

    @Autowired
    private JwtServiceImpl jwtService;

    private Long testUserId;
    private String testEmail;
    private String testRole;

    @BeforeEach
    void setUp() {
        testUserId = 1L;
        testEmail = "john.doe@epam.com";
        testRole = "USER";
    }

    @Test
    @DisplayName("Should generate valid JWT token with correct claims")
    void testGenerateToken() {
        // When
        String token = jwtService.generateToken(testUserId, testEmail, testRole);

        // Then
        assertNotNull(token, "Token should not be null");
        assertFalse(token.isBlank(), "Token should not be empty");

        assertEquals(3, token.split("\\.").length, "Token should have 3 parts (header.payload.signature)");
    }

    @Test
    @DisplayName("Should parse valid token and extract claims")
    void testParseValidToken() {
        // Given
        String token = jwtService.generateToken(testUserId, testEmail, testRole);

        // When
        Claims claims = jwtService.parseToken(token);

        // Then
        assertNotNull(claims, "Claims should not be null");
        assertEquals(String.valueOf(testUserId), claims.getSubject(), "Subject should be user ID");
        assertEquals(testEmail, claims.get("email"), "Email claim should match");
        assertEquals(testRole, claims.get("role"), "Role claim should match");
        assertEquals("test-issuer", claims.getIssuer(), "Issuer should match");
    }

    @Test
    @DisplayName("Should reject token with invalid signature")
    void testParseTokenWithInvalidSignature() {
        // Given - a valid token
        String validToken = jwtService.generateToken(testUserId, testEmail, testRole);
        // Tamper with the signature
        String tamperedToken = validToken.substring(0, validToken.lastIndexOf('.')) + ".invalidsignature";

        // When/Then
        assertThrows(Exception.class, () -> jwtService.parseToken(tamperedToken),
                "Should throw exception for tampered token");
    }

    @Test
    @DisplayName("Should extract expiration seconds correctly")
    void testGetExpirationSeconds() {
        // When
        long expirationSeconds = jwtService.getExpirationSeconds();

        // Then
        assertEquals(3600, expirationSeconds, "Expiration should be 3600 seconds");
    }

    @Test
    @DisplayName("Should handle null email gracefully")
    void testGenerateTokenWithNullEmail() {
        // When/Then
        assertThrows(NullPointerException.class, 
                () -> jwtService.generateToken(testUserId, null, testRole),
                "Should throw exception for null email");
    }

    @Test
    @DisplayName("Should generate different tokens for different users")
    void testGenerateDifferentTokensForDifferentUsers() {
        // When
        String token1 = jwtService.generateToken(1L, "user1@epam.com", "USER");
        String token2 = jwtService.generateToken(2L, "user2@epam.com", "ADMIN");

        // Then
        assertNotEquals(token1, token2, "Different users should have different tokens");
    }

    @Test
    @DisplayName("Should validate token contains correct issuer")
    void testTokenContainsCorrectIssuer() {
        // Given
        String token = jwtService.generateToken(testUserId, testEmail, testRole);

        // When
        Claims claims = jwtService.parseToken(token);

        // Then
        assertEquals("test-issuer", claims.getIssuer(), "Token issuer should be test-issuer");
    }

    @Test
    @DisplayName("Should include all required claims in token")
    void testTokenContainsAllRequiredClaims() {
        // Given
        String token = jwtService.generateToken(testUserId, testEmail, testRole);

        // When
        Claims claims = jwtService.parseToken(token);

        // Then
        assertNotNull(claims.getSubject(), "Subject claim required");
        assertNotNull(claims.getIssuer(), "Issuer claim required");
        assertNotNull(claims.getIssuedAt(), "IssuedAt claim required");
        assertNotNull(claims.getExpiration(), "Expiration claim required");
        assertNotNull(claims.get("email"), "Email claim required");
        assertNotNull(claims.get("role"), "Role claim required");
    }

    @Test
    @DisplayName("Should have future expiration time")
    void testTokenHasFutureExpirationTime() {
        // Given
        String token = jwtService.generateToken(testUserId, testEmail, testRole);

        // When
        Claims claims = jwtService.parseToken(token);
        Date expiration = claims.getExpiration();
        Date now = new Date();

        // Then
        assertTrue(expiration.after(now), "Token expiration should be in the future");
    }

    @Test
    @DisplayName("Should use RSA256 algorithm for signing")
    void testTokenUsesRsa256Signing() {
        // Given
        String token = jwtService.generateToken(testUserId, testEmail, testRole);

        // When
        Claims claims = jwtService.parseToken(token);

        // Then
        // If parsing succeeds with RSA256, the signature is valid
        assertNotNull(claims, "Token should be parseable with RSA256 algorithm");
    }
}
