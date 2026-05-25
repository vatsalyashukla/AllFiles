package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "A single test case for a generated coding question")
public class TestCaseDTO {

    @Schema(description = "Input for the test case", example = "tree = [3,9,20,null,null,15,7]")
    private String input;

    @Schema(description = "Expected output of the test case — can be a primitive, string, array or object",
            example = "[[3],[9,20],[15,7]]")
    private Object expectedOutput;

    @Schema(description = "Explanation of the test case", example = "BFS traversal of binary tree")
    private String explanation;
}
