package com.epam.codevalservice.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();

    @Test
    void handleAIServiceUnavailable_returnsServiceUnavailableResponse() {
        MockHttpServletRequest request = request();

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleAIServiceUnavailable(
                new AIServiceUnavailableException("AI service temporarily unavailable"),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getHeaders().getFirst("Retry-After")).isEqualTo("60");
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("AI_SERVICE_UNAVAILABLE");
        assertThat(response.getBody().message()).isEqualTo("AI service temporarily unavailable");
        assertThat(response.getBody().path()).isEqualTo("/api/v1/question/generate");
        assertThat(response.getBody().retryAfter()).isEqualTo(60);
    }

    @Test
    void handleRequestTimeout_returnsRequestTimeoutResponse() {
        MockHttpServletRequest request = request();

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRequestTimeout(
                new RequestTimeoutException("AI service request timed out after 30 seconds"),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.REQUEST_TIMEOUT);
        assertThat(response.getHeaders().getFirst("Retry-After")).isEqualTo("60");
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("REQUEST_TIMEOUT");
        assertThat(response.getBody().message()).isEqualTo("AI service request timed out after 30 seconds");
        assertThat(response.getBody().path()).isEqualTo("/api/v1/question/generate");
        assertThat(response.getBody().retryAfter()).isEqualTo(60);
    }

    @Test
    void handleGenerationFailed_returnsInternalServerErrorResponse() {
        MockHttpServletRequest request = request();

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGenerationFailed(
                new GenerationFailedException("response mapping failed"),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("GENERATION_FAILED");
        assertThat(response.getBody().message()).isEqualTo("Question generation failed: response mapping failed");
        assertThat(response.getBody().path()).isEqualTo("/api/v1/question/generate");
        assertThat(response.getBody().retryAfter()).isNull();
    }

    @Test
    void handleGeneral_returnsInternalErrorResponse() {
        MockHttpServletRequest request = request();

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGeneral(
                new IllegalStateException("boom"),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().error()).isEqualTo("INTERNAL_ERROR");
        assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
        assertThat(response.getBody().path()).isEqualTo("/api/v1/question/generate");
        assertThat(response.getBody().retryAfter()).isNull();
    }

    private MockHttpServletRequest request() {
        return new MockHttpServletRequest("POST", "/api/v1/question/generate");
    }
}