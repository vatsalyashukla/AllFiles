package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Assessment summary card for the user dashboard")
public record DashboardAssessmentSummaryDto(

        @Schema(description = "Unique assessment identifier", example = "a-001", requiredMode = Schema.RequiredMode.REQUIRED) String assessmentId,

        @Schema(description = "Assessment title", example = "Java Fundamentals", requiredMode = Schema.RequiredMode.REQUIRED) String title,

        @Schema(description = "Current assignment status", example = "ASSIGNED", requiredMode = Schema.RequiredMode.REQUIRED) String status,

        @Schema(description = "Timestamp when the assessment was assigned to the user", example = "2026-04-01T09:00:00Z") Instant assignedAt,

        @Schema(description = "Due date/time for the assessment", example = "2026-05-01T23:59:59Z") Instant dueAt,

        @Schema(description = "Duration of the assessment in minutes", example = "60") Integer durationMinutes,

        @Schema(description = "Number of attempts made by the user", example = "2", requiredMode = Schema.RequiredMode.REQUIRED) int attemptCount,

        @Schema(description = "Timestamp of the most recent attempt", example = "2026-04-15T10:30:00Z") Instant lastAttemptTime,

        @Schema(description = "Score from the most recent completed attempt (null if no completed attempt)", example = "85") Integer lastScore,

        @Schema(description = "Whether the user can start this assessment now", example = "true", requiredMode = Schema.RequiredMode.REQUIRED) boolean canStart,

        @Schema(description = "Whether the user can resume an in-progress attempt", example = "false", requiredMode = Schema.RequiredMode.REQUIRED) boolean canResume,

        @Schema(description = "Whether the user can review a previously completed attempt", example = "false", requiredMode = Schema.RequiredMode.REQUIRED) boolean canReview) {
}
