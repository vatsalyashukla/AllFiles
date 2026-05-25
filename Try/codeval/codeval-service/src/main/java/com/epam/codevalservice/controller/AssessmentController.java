package com.epam.codevalservice.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.epam.codevalservice.dto.AssessmentDetailDto;
import com.epam.codevalservice.dto.AssessmentRequest;
import com.epam.codevalservice.dto.AssessmentResponse;
import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.exception.ErrorResponse;
import com.epam.codevalservice.model.AssessmentTemplate;
import com.epam.codevalservice.model.Difficulty;
import com.epam.codevalservice.service.AssessmentDetailService;
import com.epam.codevalservice.service.AssessmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/assessments")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@Validated
@Tag(name = "Assessments", description = "Assessment definition and assignment access endpoints")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final AssessmentDetailService assessmentDetailService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new assessment",
            description = "Persists a new assessment definition with questions, scoring rules, and execution parameters")
    @ApiResponse(responseCode = "201", description = "Assessment created successfully",
            content = @Content(schema = @Schema(implementation = AssessmentResponse.class)))
    @ApiResponse(responseCode = "400", description = "Validation failure - structured violations array returned")
    @ApiResponse(responseCode = "409", description = "Duplicate question IDs or title constraint violation")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<AssessmentResponse> createAssessment(
            @Valid @RequestBody AssessmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assessmentService.createAssessment(request));
    }

    @GetMapping("/{assessmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Retrieve an assessment",
            description = "Returns the complete assessment definition including all questions and scoring rules")
    @ApiResponse(responseCode = "200", description = "Assessment retrieved successfully",
            content = @Content(schema = @Schema(implementation = AssessmentResponse.class)))
    @ApiResponse(responseCode = "404", description = "Assessment not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<AssessmentResponse> getAssessment(
            @Parameter(description = "Unique assessment identifier", example = "a-001", required = true)
            @PathVariable String assessmentId) {
        return ResponseEntity.ok(assessmentService.getAssessment(assessmentId));
    }

    @PutMapping("/{assessmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update an assessment",
            description = "Overwrites all mutable fields of an existing assessment definition")
    @ApiResponse(responseCode = "200", description = "Assessment updated successfully",
            content = @Content(schema = @Schema(implementation = AssessmentResponse.class)))
    @ApiResponse(responseCode = "400", description = "Validation failure - structured violations array returned")
    @ApiResponse(responseCode = "404", description = "Assessment not found")
    @ApiResponse(responseCode = "409", description = "Duplicate question IDs or title constraint violation")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<AssessmentResponse> updateAssessment(
            @Parameter(description = "Unique assessment identifier", example = "a-001", required = true)
            @PathVariable String assessmentId,
            @Valid @RequestBody AssessmentRequest request) {
        return ResponseEntity.ok(assessmentService.updateAssessment(assessmentId, request));
    }

    @DeleteMapping("/{assessmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete an assessment",
            description = "Marks an assessment definition as deleted (soft delete) and hides it from active listings")
    @ApiResponse(responseCode = "204", description = "Assessment deleted successfully")
    @ApiResponse(responseCode = "404", description = "Assessment not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<Void> deleteAssessment(
            @Parameter(description = "Unique assessment identifier", example = "a-001", required = true)
            @PathVariable String assessmentId) {
        assessmentService.deleteAssessment(assessmentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "List assessments",
            description = "Returns a paginated list of assessments with optional difficulty and template filters")
    @ApiResponse(responseCode = "200", description = "List returned successfully")
    @ApiResponse(responseCode = "400", description = "Invalid pagination parameters")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<PagedResponse<AssessmentResponse>> listAssessments(
            @Parameter(description = "0-based page number", example = "0")
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "page must be >= 0") int page,

            @Parameter(description = "Page size (1 - 100)", example = "20")
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "size must be >= 1")
            @Max(value = 100, message = "size must be <= 100") int size,

            @Parameter(description = "Filter by difficulty level",
                    schema = @Schema(allowableValues = {"BEGINNER", "INTERMEDIATE", "ADVANCED", "EXPERT"}))
            @RequestParam(required = false) Difficulty difficulty,

            @Parameter(description = "Filter by template type",
                    schema = @Schema(allowableValues = {"TIMED_INTERVIEW", "OPEN_ENDED", "MCQ", "CODING"}))
            @RequestParam(required = false) AssessmentTemplate template) {

        PagedResponse<AssessmentResponse> result = assessmentService.listAssessments(
                difficulty, template, PageRequest.of(page, size));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{assessmentId}/detail")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Get assessment detail",
            description = "Returns details of a specific assessment if the authenticated user has an active assignment for it")
    @ApiResponse(responseCode = "200", description = "Assessment detail retrieved successfully",
            content = @Content(schema = @Schema(implementation = AssessmentDetailDto.class)))
    @ApiResponse(responseCode = "401", description = "Authentication required",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Access denied - user is not assigned or assignment is completed/expired",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Assessment not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<AssessmentDetailDto> getAssessmentDetail(
            @Parameter(description = "Assessment ID", example = "a-001", required = true)
            @PathVariable String assessmentId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        AssessmentDetailDto detail = assessmentDetailService.getDetail(assessmentId, authentication.getName());
        return ResponseEntity.ok(detail);
    }
}
