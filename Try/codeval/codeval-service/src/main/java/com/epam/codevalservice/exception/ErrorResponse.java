package com.epam.codevalservice.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Standard error response body")
public record ErrorResponse(
        @Schema(description = "HTTP status code", example = "404")
        Integer status,

        @Schema(description = "Machine-readable error code", example = "AI_SERVICE_UNAVAILABLE")
        String error,

        @Schema(description = "Human-readable error message", example = "AI service is temporarily unavailable. Please try again later.")
        String message,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        @Schema(description = "Error timestamp", example = "2026-05-06T14:30:00Z")
        LocalDateTime timestamp,

        @Schema(description = "Request path that triggered the error", example = "/api/v1/question/generate")
        String path,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "Seconds to wait before retrying (present on 503 and 429 responses)", example = "60")
        Integer retryAfter,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "Structured list of field validation violations (present on 400 responses)")
        List<ViolationDetail> violations) {
}
