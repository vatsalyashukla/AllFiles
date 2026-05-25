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
@Schema(description = "Custom flow DTO containing the generated question and solution.")
public class CustomFlowDTO {

    @Schema(description = "Generated or selected question", example = "Implement a function to reverse a string.")
    private String question;

    @Schema(description = "Solution for the question", example = "public String reverse(String value) { return new StringBuilder(value).reverse().toString(); }")
    private String solution;
}