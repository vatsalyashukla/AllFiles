package com.epam.codevalservice.dto;

import com.epam.codevalservice.model.SubmissionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Response body for a code submission")
public record SubmissionResponse(
        @Schema(description = "Unique submission identifier", example = "sub-789")
        String submissionId,

        @Schema(description = "ID of the submitting user", example = "user-123")
        String userId,

        @Schema(description = "Programming language", example = "java")
        String language,

        @Schema(description = "SHA-256 hash of the submitted code", example = "abc123def456")
        String codeHash,

        @Schema(description = "Current evaluation status of the submission")
        SubmissionStatus status,

        @Schema(description = "URL to poll for status updates",
                example = "/api/v1/submissions/sub-789")
        String statusUrl,

        @Schema(description = "URL to retrieve evaluation results",
                example = "/api/v1/results/sub-789")
        String resultUrl,

        @Schema(description = "Submission creation timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp")
        LocalDateTime updatedAt) {
}
