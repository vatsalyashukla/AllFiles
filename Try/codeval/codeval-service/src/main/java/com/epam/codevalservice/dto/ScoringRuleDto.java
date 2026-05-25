package com.epam.codevalservice.dto;

import com.epam.codevalservice.model.ScoringRuleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Scoring rule definition for an assessment")
public record ScoringRuleDto(
        @NotBlank(message = "ruleId must not be blank")
        @Schema(description = "Unique identifier for this scoring rule", example = "sr-001",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String ruleId,

        @NotNull(message = "type must not be null")
        @Schema(description = "Scoring rule type", example = "WEIGHTED",
                requiredMode = Schema.RequiredMode.REQUIRED)
        ScoringRuleType type,

        @DecimalMin(value = "0.0", message = "weight must be >= 0.0")
        @DecimalMax(value = "1.0", message = "weight must be <= 1.0")
        @Schema(description = "Weight contribution of this rule (0.0 - 1.0)", example = "0.3")
        Double weight,

        @NotBlank(message = "questionId must not be blank")
        @Schema(description = "Question this rule applies to", example = "q-001",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String questionId,

        @DecimalMin(value = "0.0", message = "minScore must be >= 0.0")
        @DecimalMax(value = "100.0", message = "minScore must be <= 100.0")
        @Schema(description = "Minimum achievable score for this rule", example = "0.0")
        Double minScore,

        @DecimalMin(value = "0.0", message = "maxScore must be >= 0.0")
        @DecimalMax(value = "100.0", message = "maxScore must be <= 100.0")
        @Schema(description = "Maximum achievable score for this rule", example = "100.0")
        Double maxScore) {
}
