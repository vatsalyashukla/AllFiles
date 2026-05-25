package com.epam.codevalservice.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Loads RSA keys for JWT signing/verification.
 * <p>
 * Keys are loaded from an external location resolved in this order:
 * <ol>
 *   <li>Environment variable (raw key contents) — {@code JWT_PRIVATE_KEY} / {@code JWT_PUBLIC_KEY}</li>
 *   <li>External file path from properties — {@code jwt.private-key.path} / {@code jwt.public-key.path}</li>
 *   <li>Classpath fallback (DEV ONLY) — {@code keys/private_key.b64} / {@code keys/public_key.b64}</li>
 * </ol>
 * Private keys must NEVER be committed to source control. Use env vars or a
 * secrets manager (AWS Secrets Manager, Vault, etc.) in non-dev environments.
 */
@Component
public class KeyLoader {

    private static final String ENV_PRIVATE = "JWT_PRIVATE_KEY";
    private static final String ENV_PUBLIC  = "JWT_PUBLIC_KEY";

    @Value("${jwt.private-key.path:}")
    private String privateKeyPath;

    @Value("${jwt.public-key.path:}")
    private String publicKeyPath;

    public String loadPrivateKey() {
        return loadKey(ENV_PRIVATE, privateKeyPath, "keys/private_key.b64");
    }

    public String loadPublicKey() {
        return loadKey(ENV_PUBLIC, publicKeyPath, "keys/public_key.b64");
    }

    private String loadKey(String envVar, String filePath, String classpathFallback) {
        String fromEnv = System.getenv(envVar);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        if (filePath != null && !filePath.isBlank()) {
            try {
                return Files.readString(Path.of(filePath), StandardCharsets.UTF_8);
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to load key from file " + filePath, ex);
            }
        }
        try {
            ClassPathResource resource = new ClassPathResource(classpathFallback);
            return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "No JWT key configured. Set env var " + envVar
                            + " or property for path, or provide " + classpathFallback
                            + " on classpath.", ex);
        }
    }
}
