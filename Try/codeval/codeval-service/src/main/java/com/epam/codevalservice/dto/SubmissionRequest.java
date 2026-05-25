package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

@Schema(description = "Request body for code submission")
public record SubmissionRequest(

        @NotBlank(message = "Language must not be blank")
        @Pattern(regexp = "^(java|python|cpp|javascript)$",
                 message = "Language must be one of: java, python, cpp, javascript")
        @Schema(description = "Programming language of the submitted code",
                example = "java",
                requiredMode = Schema.RequiredMode.REQUIRED,
                allowableValues = {"java", "python", "cpp", "javascript"})
        String language,

        @NotBlank(message = "Code must not be blank")
        @Size(max = 1048576, message = "Code must not exceed 1 MB")
        @Schema(description = "Source code to evaluate",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String code,

        @Schema(description = "List of test cases to run against the submitted code")
        List<TestCaseDTO> testCases,

        @NotBlank(message = "User ID must not be blank")
        @Schema(description = "ID of the submitting user",
                example = "user-123",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String userId,

        @Schema(description = "Additional metadata (e.g. challengeId, timestamp)")
        Map<String, String> metadata
) {}
