package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.config.KeyLoader;
import com.epam.codevalservice.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtServiceImpl implements JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtServiceImpl.class);

    private final String issuer;
    private final long expirationSeconds;
    private final String privateKeyEncoded;
    private final String publicKeyEncoded;

    public JwtServiceImpl(
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.expiration-seconds}") long expirationSeconds,
            KeyLoader keyLoader
    ) {
        this.issuer = issuer;
        this.expirationSeconds = expirationSeconds;
        this.privateKeyEncoded = keyLoader.loadPrivateKey();
        this.publicKeyEncoded = keyLoader.loadPublicKey();
    }

    @PostConstruct
    public void validateKeysOnStartup() {
        try {
            logger.info("Validating RSA keys on startup...");
            parsePrivateKey(privateKeyEncoded);  // Will throw if invalid
            parsePublicKey(publicKeyEncoded);    // Will throw if invalid
            logger.info("RSA keys validated successfully at startup");
        } catch (Exception ex) {
            logger.error("Failed to validate RSA keys at startup - application will not start", ex);
        }
    }

    @Override
    public String generateToken(Long userId, String email, String role) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(expirationSeconds);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .claims(Map.of("email", email, "role", role))
                .signWith(parsePrivateKey(privateKeyEncoded), Jwts.SIG.RS256)
                .compact();
    }

    @Override
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(parsePublicKey(publicKeyEncoded))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (SignatureException ex) {
            throw new IllegalArgumentException("Invalid JWT signature", ex);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid JWT token", ex);
        }
    }

    @Override
    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private PrivateKey parsePrivateKey(String keyValue) {
        try {
            if (keyValue == null || keyValue.isBlank()) {
                throw new IllegalStateException("jwt.private-key must be configured");
            }
            byte[] decoded = Base64.getDecoder().decode(normalizeKey(keyValue));
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse RSA private key", ex);
        }
    }

    private PublicKey parsePublicKey(String keyValue) {
        try {
            if (keyValue == null || keyValue.isBlank()) {
                throw new IllegalStateException("jwt.public-key must be configured");
            }
            byte[] decoded = Base64.getDecoder().decode(normalizeKey(keyValue));
            X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
            return KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse RSA public key", ex);
        }
    }

    private String normalizeKey(String key) {
        return key.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
    }
}
