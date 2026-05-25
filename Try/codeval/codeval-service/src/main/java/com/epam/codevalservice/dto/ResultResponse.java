package com.epam.codevalservice.dto;

import com.epam.codevalservice.model.EvaluationResult;
import com.epam.codevalservice.model.SubmissionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Response body for evaluation results")
public record ResultResponse(
        @Schema(description = "Associated submission identifier", example = "sub-789")
        String submissionId,

        @Schema(description = "Current submission status")
        SubmissionStatus status,

        @Schema(description = "Overall evaluation result")
        EvaluationResult overallResult,

        @Schema(description = "Individual test case results")
        List<TestResultDto> testResults,

        @Schema(description = "Total execution time in milliseconds", example = "120")
        Integer totalExecutionTimeMs,

        @Schema(description = "Memory used during execution in MB", example = "12")
        Integer memoryUsedMb,

        @Schema(description = "Timestamp when evaluation completed")
        LocalDateTime completedAt) {
}
