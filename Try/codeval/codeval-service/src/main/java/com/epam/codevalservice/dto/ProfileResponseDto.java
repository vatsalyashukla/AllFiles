package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User profile response")
public record ProfileResponseDto(

        @Schema(description = "Unique user identifier", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,

        @Schema(description = "User email address", example = "user@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @Schema(description = "User role (ADMIN or USER)", example = "USER", requiredMode = Schema.RequiredMode.REQUIRED)
        String role
) {
}
