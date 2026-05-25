package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Paged response wrapper")
public record PagedResponse<T>(
        @Schema(description = "Page content")
        List<T> content,

        @Schema(description = "Current page number (0-based)", example = "0")
        int pageNumber,

        @Schema(description = "Number of items per page", example = "20")
        int pageSize,

        @Schema(description = "Total number of elements across all pages", example = "500")
        long totalElements,

        @Schema(description = "Total number of pages", example = "25")
        int totalPages) {
}
