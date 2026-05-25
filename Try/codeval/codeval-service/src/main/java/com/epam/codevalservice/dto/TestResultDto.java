package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Result of a single test case execution")
public record TestResultDto(
        @Schema(description = "Test case identifier", example = "test-1")
        String testId,

        @Schema(description = "Test result: PASSED or FAILED", example = "PASSED")
        String result,

        @Schema(description = "Actual output produced by the submitted code", example = "5")
        String output,

        @Schema(description = "Expected output", example = "5")
        String expectedOutput,

        @Schema(description = "Execution time for this test case in milliseconds", example = "45")
        Long executionTimeMs) {
}
