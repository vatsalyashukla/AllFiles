package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body for AI-assisted coding question generation")
public class GenerateQuestionRequest {

    private static final String DIFFICULTY_PATTERN = "BEGINNER|INTERMEDIATE|ADVANCED";

    @NotNull(message = "Topic is required")
    @NotEmpty(message = "Topic must not be empty")
    @Size(max = 200, message = "Topic must not exceed 200 characters")
    @Schema(description = "Main topic for the question", example = "Graph Algorithms", requiredMode = Schema.RequiredMode.REQUIRED)
    private String topic;

    @Size(max = 200, message = "Subtopic must not exceed 200 characters")
    @Schema(description = "Subtopic or specific area within the topic", example = "Breadth First Search")
    private String subtopic;

    @NotNull(message = "Difficulty is required")
    @NotEmpty(message = "Difficulty must not be empty")
    @Pattern(regexp = DIFFICULTY_PATTERN,
            message = "Difficulty must be one of: BEGINNER, INTERMEDIATE, ADVANCED")
    private String difficulty;

    @Size(max = 500, message = "Custom input must not exceed 500 characters")
    @Schema(description = "Custom instructions or context for question generation", example = "Focus on edge cases with empty graphs")
    private String customInput;

    @NotNull(message = "Number of test cases is required")
    @Min(value = 1, message = "Number of test cases must be at least 1")
    @Schema(description = "Number of test cases to generate", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer numberOfTestCases;
}
