package com.epam.codevalservice.dto;

import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import com.epam.codevalservice.validation.ValidScoringIntegrity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@ValidScoringIntegrity
@Schema(description = "Request body for creating or updating an assessment definition")
public record AssessmentRequest(
        @NotBlank(message = "title must not be blank")
        @Schema(description = "Assessment title (unique)", example = "Java Advanced Concurrency",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String title,

        @Schema(description = "Detailed description of the assessment",
                example = "Assessment covering thread pools and synchronization")
        String description,

        @NotNull(message = "difficulty must not be null")
        @Schema(description = "Difficulty level", example = "ADVANCED",
                allowableValues = {"BEGINNER", "INTERMEDIATE", "ADVANCED", "EXPERT"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        Difficulty difficulty,

        @NotNull(message = "template must not be null")
        @Schema(description = "Assessment template type", example = "TIMED_INTERVIEW",
                allowableValues = {"TIMED_INTERVIEW", "OPEN_ENDED", "MCQ", "CODING"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        AssessmentTemplate template,

        @NotNull(message = "durationMinutes must not be null")
        @Min(value = 1, message = "durationMinutes must be >= 1")
        @Max(value = 1440, message = "durationMinutes must be <= 1440")
        @Schema(description = "Assessment duration in minutes (1 - 1440)", example = "90",
                requiredMode = Schema.RequiredMode.REQUIRED)
        Integer durationMinutes,

        @NotNull(message = "maxAttempts must not be null")
        @Min(value = 1, message = "maxAttempts must be >= 1")
        @Schema(description = "Maximum allowed attempts", example = "3",
                requiredMode = Schema.RequiredMode.REQUIRED)
        Integer maxAttempts,

        @DecimalMin(value = "0.0", message = "passingPercentage must be >= 0.0")
        @DecimalMax(value = "100.0", message = "passingPercentage must be <= 100.0")
        @Schema(description = "Minimum passing percentage (0.0 - 100.0)", example = "70.0")
        Double passingPercentage,

        @NotEmpty(message = "questionIds must not be empty")
        @Schema(description = "Ordered list of question identifiers",
                example = "[\"q-001\", \"q-002\", \"q-003\"]",
                requiredMode = Schema.RequiredMode.REQUIRED)
        List<@NotBlank(message = "questionId must not be blank") String> questionIds,

        @Valid
        @Schema(description = "Scoring rules applied during evaluation")
        List<@NotNull(message = "scoringRule must not be null") ScoringRuleDto> scoringRules) {
}
