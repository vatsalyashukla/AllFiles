package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.epam.codevalservice.model.DifficultyLevel;
import com.epam.codevalservice.model.QuestionType;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public abstract class BaseQuestionPayloadDto {

    @Schema(description = "Unique identifier", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
            accessMode = Schema.AccessMode.READ_ONLY)
    private UUID id;

    @Schema(description = "Short title displayed for the question", example = "Binary Tree Level Order Traversal")
    @NotBlank(message = "title is required")
    private String title;

    @Schema(description = "Primary subject area", example = "Data Structures")
    @Size(max = 200, message = "Topic must not exceed 200 characters")
    private String topic;

    @Schema(description = "More specific area within the topic", example = "Binary Trees")
    @Size(max = 200, message = "Subtopic must not exceed 200 characters")
    private String subtopic;

    @Schema(description = "Full coding question statement shown to the candidate")
    @NotBlank(message = "codingQuestion is required")
    private String codingQuestion;

    @Schema(description = "Question format", example = "SHORT_ANSWER")
    @NotNull(message = "questionType is required")
    private QuestionType questionType;

    @Schema(description = "Difficulty label", example = "BEGINNER")
    @NotNull(message = "difficulty is required")
    private DifficultyLevel difficulty;

    @Schema(description = "Optional custom input instructions or constraints")
    @Size(max = 500, message = "Custom input must not exceed 500 characters")
    private String customInput;

    @Schema(description = "Expected total number of test cases", example = "8")
    @Min(value = 1, message = "Number of test cases must be at least 1")
    private Integer numberOfTestCases;

    @Schema(description = "Starter code or sample implementation shown to the user")
    private String sampleCode;

    @Schema(description = "Visible sample test cases")
    @NotEmpty(message = "sampleTestCases must not be empty")
    private List<TestCaseDTO> sampleTestCases;

    @Schema(description = "Hidden edge test cases used for evaluation")
    private List<TestCaseDTO> hiddenEdgeTestCases;

    @Schema(description = "Validation result for generated or authored content", example = "VALID")
    private ValidationResult validationResult;

    @Schema(description = "Confidence score from generation or validation pipeline", example = "0.93")
    private Double confidenceScore;

    @Schema(description = "Warnings associated with the payload")
    private List<String> warningMessages;

    @Schema(description = "Searchable tags attached to the payload")
    private Set<String> tags;

    @Schema(description = "Programming language associated with the payload", example = "Java")
    @NotBlank(message = "language is required")
    private String language;

    @Schema(description = "Creation timestamp in UTC", accessMode = Schema.AccessMode.READ_ONLY)
    private Instant createdAt;

    @Schema(description = "Last update timestamp in UTC", accessMode = Schema.AccessMode.READ_ONLY)
    private Instant updatedAt;

    @Schema(description = "Identifier of the user who created the payload", example = "user-42")
    private String createdBy;
}