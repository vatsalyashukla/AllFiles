package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.PagedResponse;
import com.epam.codevalservice.dto.SubmissionRequest;
import com.epam.codevalservice.dto.SubmissionResponse;
import com.epam.codevalservice.model.SubmissionStatus;
import com.epam.codevalservice.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
@Tag(name = "Submissions", description = "Code submission management endpoints")
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    @Operation(summary = "Submit code for evaluation",
               description = "Accepts a code submission and queues it for background evaluation")
    @ApiResponse(responseCode = "202", description = "Submission accepted and queued")
    @ApiResponse(responseCode = "400", description = "Invalid request or unsupported language")
    @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<SubmissionResponse> createSubmission(
            @Valid @RequestBody SubmissionRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(submissionService.createSubmission(request));
    }

    @GetMapping("/{submissionId}")
    @PostAuthorize("hasRole('ADMIN') or returnObject.body.userId == authentication.name")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get submission details",
               description = "Retrieves submission details and current evaluation status")
    @ApiResponse(responseCode = "200", description = "Submission found")
    @ApiResponse(responseCode = "404", description = "Submission not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<SubmissionResponse> getSubmission(
            @Parameter(description = "Unique submission identifier",
                       example = "sub-789", required = true)
            @PathVariable String submissionId) {
        return ResponseEntity.ok(submissionService.getSubmission(submissionId));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or #userId == #email or #userId == null")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List submissions",
               description = "Returns a paginated list of submissions with optional filters")
    @ApiResponse(responseCode = "200", description = "List returned successfully")
    @ApiResponse(responseCode = "400", description = "Invalid filter parameters")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<PagedResponse<SubmissionResponse>> listSubmissions(
            @Parameter(description = "Filter by user ID", example = "user-123")
            @P("userId")
            @RequestParam(required = false) String userId,
            @Parameter(description = "Filter by submission status", example = "COMPLETED")
            @RequestParam(required = false) SubmissionStatus status,
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(hidden = true)
            @P("email")
            @AuthenticationPrincipal(expression = "username") String email,
            @Parameter(hidden = true)
            Authentication authentication) {
                validatePagination(page, size);
        String effectiveUserId = userId;
        if (!isAdmin(authentication) && effectiveUserId == null) {
            effectiveUserId = email;
        }
        return ResponseEntity.ok(
                submissionService.listSubmissions(effectiveUserId, status, PageRequest.of(page, size)));
    }

        private static final int MAX_PAGE_SIZE = 100;

        private void validatePagination(int page, int size) {
                if (page < 0) {
                        throw new IllegalArgumentException("page must be >= 0");
                }
                if (size <= 0 || size > MAX_PAGE_SIZE) {
                        throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
                }
        }

    @DeleteMapping("/{submissionId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete a submission",
               description = "Soft-deletes a submission for GDPR compliance")
    @ApiResponse(responseCode = "204", description = "Submission deleted successfully")
    @ApiResponse(responseCode = "404", description = "Submission not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<Void> deleteSubmission(
            @Parameter(description = "Unique submission identifier",
                       example = "sub-789", required = true)
            @PathVariable String submissionId) {
        submissionService.deleteSubmission(submissionId);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
