package com.epam.codevalservice.dto;

import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Assessment definition response payload")
public record AssessmentResponse(
        @Schema(description = "Unique assessment identifier", example = "a-001")
        String id,

        @Schema(description = "Assessment title", example = "Java Advanced Concurrency")
        String title,

        @Schema(description = "Detailed description of the assessment")
        String description,

        @Schema(description = "Difficulty level", example = "ADVANCED")
        Difficulty difficulty,

        @Schema(description = "Assessment template type", example = "TIMED_INTERVIEW")
        AssessmentTemplate template,

        @Schema(description = "Assessment duration in minutes", example = "90")
        Integer durationMinutes,

        @Schema(description = "Maximum allowed attempts", example = "3")
        Integer maxAttempts,

        @Schema(description = "Minimum passing percentage", example = "70.0")
        Double passingPercentage,

        @Schema(description = "Ordered list of question identifiers",
                example = "[\"q-001\", \"q-002\", \"q-003\"]")
        List<String> questionIds,

        @Schema(description = "Scoring rules applied during evaluation")
        List<ScoringRuleDto> scoringRules,

        @Schema(description = "Record creation timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Record last update timestamp")
        LocalDateTime updatedAt) {
}
