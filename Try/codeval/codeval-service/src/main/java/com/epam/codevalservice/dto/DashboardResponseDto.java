package com.epam.codevalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Top-level dashboard response containing the authenticated user's assessment summaries")
public record DashboardResponseDto(

        @Schema(description = "List of assessment summaries assigned to the authenticated user", requiredMode = Schema.RequiredMode.REQUIRED) List<DashboardAssessmentSummaryDto> assessments) {
}
