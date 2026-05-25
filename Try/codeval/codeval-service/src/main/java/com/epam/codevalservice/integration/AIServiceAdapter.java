package com.epam.codevalservice.integration;

import com.epam.codevalservice.config.AIServiceProperties;
import com.epam.codevalservice.dto.GenerateQuestionRequest;
import com.epam.codevalservice.dto.GeneratedQuestionResponse;
import com.epam.codevalservice.exception.AIServiceUnavailableException;
import com.epam.codevalservice.exception.GenerationFailedException;
import com.epam.codevalservice.exception.RequestTimeoutException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Adapter responsible for all communication with the external AI service.
 * Implements retry-with-exponential-backoff and a sliding-window circuit breaker.
 * The adapter is advisory and read-only: no data is persisted regardless of outcome.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AIServiceAdapter {

    private final RestClient aiRestClient;
    private final AIServiceProperties properties;

    // Circuit breaker state (in-memory, per instance)
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicBoolean circuitOpen = new AtomicBoolean(false);
    private volatile long windowStartMs = System.currentTimeMillis();

    /**
     * Proxies the admin generation request to the external question-generation module.
     * Applies retry logic and circuit breaker before and after each attempt.
     *
     * @param request validated generation request from the controller
     * @return upstream generated question response
     */
    public GeneratedQuestionResponse generateQuestion(GenerateQuestionRequest request) {
        if (!properties.isEnabled()) {
            throw new AIServiceUnavailableException("AI service integration is disabled");
        }
        return executeWithRetry(request);
    }

    // ─── Retry + circuit breaker orchestration ──────────────────────────────────

    private GeneratedQuestionResponse executeWithRetry(GenerateQuestionRequest request) {
        checkCircuitBreaker();

        RuntimeException lastException = null;
        long backoffMs = 1000L;

        for (int attempt = 1; attempt <= properties.getRetryMaxAttempts(); attempt++) {
            try {
                log.debug("AI service call attempt {}/{}", attempt, properties.getRetryMaxAttempts());
                long start = System.currentTimeMillis();
                GeneratedQuestionResponse response = callAIService(request);
                log.info("AI service responded in {}ms on attempt {}", System.currentTimeMillis() - start, attempt);
                recordSuccess();
                return response;
            } catch (GenerationFailedException e) {
                // Non-retryable: invalid response from AI service
                recordFailure();
                throw e;
            } catch (AIServiceUnavailableException | RequestTimeoutException e) {
                lastException = e;
                recordFailure();
                log.warn("AI service call failed (attempt {}/{}): {}", attempt, properties.getRetryMaxAttempts(), e.getMessage());

                if (circuitOpen.get()) {
                    throw new AIServiceUnavailableException("Circuit breaker opened after repeated failures. AI service temporarily unavailable.");
                }
                if (attempt < properties.getRetryMaxAttempts()) {
                    sleep(backoffMs);
                    backoffMs = (long) (backoffMs * properties.getRetryBackoffMultiplier());
                }
            }
        }

        if (lastException instanceof RequestTimeoutException timeoutException) {
            throw timeoutException;
        }

        String cause = defaultMessage(lastException, "unknown error");
        log.error("AI service unavailable after {} attempts: {}", properties.getRetryMaxAttempts(), cause, lastException);
        throw new AIServiceUnavailableException(
                "AI service unavailable after " + properties.getRetryMaxAttempts() + " attempts: " + cause,
                lastException);
    }

    // ─── HTTP call ──────────────────────────────────────────────────────────────

    private GeneratedQuestionResponse callAIService(GenerateQuestionRequest request) {
        try {
            GeneratedQuestionResponse response = aiRestClient.post()
                    .uri("/api/v1/question/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(GeneratedQuestionResponse.class);

            if (response == null) {
                throw new GenerationFailedException("AI service returned an empty response");
            }
            return response;

        } catch (HttpClientErrorException e) {
            int statusCode = e.getStatusCode().value();
            if (statusCode == 429) {
                throw new AIServiceUnavailableException("AI service rate limit exceeded");
            }
            log.error("AI service client error {}: {}", statusCode, e.getMessage());
            throw new GenerationFailedException(
                    "AI service returned an unexpected response (HTTP " + statusCode + ")");
        } catch (HttpServerErrorException e) {
            throw new AIServiceUnavailableException("AI service server error " + e.getStatusCode());
        } catch (ResourceAccessException e) {
            if (isTimeout(e)) {
                throw new RequestTimeoutException(
                        "AI service request timed out after " + properties.getTimeoutSeconds() + " seconds");
            }
            log.error("AI service connection failed: {}", defaultMessage(e, "unknown transport error"), e);
            throw new AIServiceUnavailableException("AI service is temporarily unreachable", e);
        } catch (RestClientException e) {
            log.error("AI service connection failed: {}", defaultMessage(e, "unknown client error"), e);
            throw new AIServiceUnavailableException("AI service is temporarily unreachable", e);
        }
    }

    // ─── Circuit breaker ────────────────────────────────────────────────────────

    private void checkCircuitBreaker() {
        long windowMs = (long) properties.getCircuitBreakerWindowSeconds() * 1000;
        long now = System.currentTimeMillis();

        if (now - windowStartMs > windowMs) {
            // Window expired — reset
            failureCount.set(0);
            circuitOpen.set(false);
            windowStartMs = now;
        }

        if (circuitOpen.get()) {
            throw new AIServiceUnavailableException(
                    "Circuit breaker is OPEN. AI service is temporarily unavailable. Please try again later.");
        }
    }

    private void recordFailure() {
        int failures = failureCount.incrementAndGet();
        if (failures >= properties.getCircuitBreakerThreshold()) {
            circuitOpen.set(true);
            log.warn("Circuit breaker OPENED after {} failures within the window", failures);
        }
    }

    private void recordSuccess() {
        failureCount.set(0);
        circuitOpen.set(false);
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new AIServiceUnavailableException("AI service retry interrupted", ie);
        }
    }

    private boolean isTimeout(ResourceAccessException exception) {
        String message = defaultMessage(exception, "").toLowerCase(Locale.ROOT);
        return message.contains("read timed out")
                || message.contains("timed out")
                || message.contains("sockettimeoutexception");
    }

    private String defaultMessage(Throwable throwable, String fallback) {
        if (throwable == null) {
            return fallback;
        }

        String message = throwable.getMessage();
        if (message != null && !message.isBlank()) {
            return message;
        }

        Throwable cause = throwable.getCause();
        if (cause != null && cause.getMessage() != null && !cause.getMessage().isBlank()) {
            return cause.getMessage();
        }

        return fallback;
    }
}
