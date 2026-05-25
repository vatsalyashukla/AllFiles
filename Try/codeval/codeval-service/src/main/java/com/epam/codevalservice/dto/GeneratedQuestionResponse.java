package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI-assisted coding question generation response.")
public class GeneratedQuestionResponse {

    @Schema(description = "Generated coding question", example = "Implement breadth-first traversal for a binary tree.")
    private String codingQuestion;

    @Schema(description = "Sample code for the generated question", example = "public List<List<Integer>> levelOrder(TreeNode root) { ... }")
    private String sampleCode;

    @Schema(description = "Sample test cases for validating the solution")
    private List<TestCaseDTO> sampleTestCases;

    @Schema(description = "Hidden edge test cases for deeper validation")
    private List<TestCaseDTO> hiddenEdgeTestCases;

    @Schema(description = "Validation result for the generated output", example = "VALID")
    private String validationResult;

    @Schema(description = "Confidence score assigned by the AI generation process", example = "0.94")
    private Double confidenceScore;

    @Schema(description = "Warning messages returned during generation", example = "[\"Edge cases were inferred from the prompt\"]")
    private List<String> warningMessages;
}
