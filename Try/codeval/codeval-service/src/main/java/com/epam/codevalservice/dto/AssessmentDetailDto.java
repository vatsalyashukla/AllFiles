package com.epam.codevalservice.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Assessment detail response for an assigned user")
public record AssessmentDetailDto(

        @Schema(description = "Unique assessment identifier", example = "a-001", requiredMode = Schema.RequiredMode.REQUIRED)
        String id,

        @Schema(description = "Assessment title", example = "Java Fundamentals", requiredMode = Schema.RequiredMode.REQUIRED)
        String title,

        @Schema(description = "Duration of the assessment in minutes", example = "60", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer durationMinutes,

        @Schema(description = "Current assignment status", example = "IN_PROGRESS", requiredMode = Schema.RequiredMode.REQUIRED)
        String assignmentStatus,

        @Schema(description = "Timestamp when the assessment was assigned", example = "2026-05-01T09:00:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant assignedAt,

        @Schema(description = "Deadline by which the assessment must be completed", example = "2026-05-08T09:00:00Z")
        Instant dueAt
) {
}
