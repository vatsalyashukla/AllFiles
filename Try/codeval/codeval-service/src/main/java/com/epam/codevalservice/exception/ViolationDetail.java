package com.epam.codevalservice.exception;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Individual field validation violation")
public record ViolationDetail(
        @Schema(description = "Field that failed validation", example = "title")
        String field,

        @Schema(description = "Rejected value", example = "")
        Object rejectedValue,

        @Schema(description = "Validation error message", example = "must not be blank")
        String message) {
}
