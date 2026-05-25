package com.epam.codevalservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ai.service")
public class AIServiceProperties {

    private boolean enabled = true;

    /** Base URL of the external AI service. Overridden at runtime via AI_SERVICE_URL env var. */
    private String baseUrl = "http://localhost:8081";

    /** API key for the AI service. Never log or expose this value. */
    private String apiKey = "";

    /** Per-request connect and read timeout in seconds. */
    private int timeoutSeconds = 30;

    /** Maximum number of retry attempts on transient failures. */
    private int retryMaxAttempts = 3;

    /** Exponential backoff multiplier applied between retry attempts. */
    private double retryBackoffMultiplier = 2.0;

    /** Number of failures within the window required to open the circuit breaker. */
    private int circuitBreakerThreshold = 5;

    /** Sliding window duration in seconds for the circuit breaker. */
    private int circuitBreakerWindowSeconds = 30;
}
