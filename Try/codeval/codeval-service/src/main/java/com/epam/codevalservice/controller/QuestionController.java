package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.QuestionDraftDto;
import com.epam.codevalservice.dto.QuestionDto;
import com.epam.codevalservice.model.DifficultyLevel;
import com.epam.codevalservice.model.QuestionFilterCriteria;
import com.epam.codevalservice.model.QuestionStatus;
import com.epam.codevalservice.model.QuestionType;
import com.epam.codevalservice.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/questions")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@Validated
@Tag(name = "Question Management", description = "CRUD and draft endpoints for managing coding questions")
public class QuestionController {

    private final QuestionService questionService;

    // ─────────────────────────────────────────────────────────
    // QUESTION CRUD
    // ─────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create a question", description = "Creates a published question record from the supplied payload")
    @ApiResponse(responseCode = "201", description = "Question created",
            content = @Content(schema = @Schema(implementation = QuestionDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid question payload")
    public ResponseEntity<QuestionDto> createQuestion(@RequestBody QuestionDto request) {
        validateRequiredQuestionFields(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(questionService.createQuestion(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a question", description = "Fetches a single question by its identifier")
    @ApiResponse(responseCode = "200", description = "Question returned",
            content = @Content(schema = @Schema(implementation = QuestionDto.class)))
    @ApiResponse(responseCode = "404", description = "Question not found")
    public ResponseEntity<QuestionDto> getQuestion(@PathVariable UUID id) {
        return ResponseEntity.ok(questionService.getQuestionById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a question", description = "Updates a question by replacing its mutable fields")
    @ApiResponse(responseCode = "200", description = "Question updated",
            content = @Content(schema = @Schema(implementation = QuestionDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid question payload")
    @ApiResponse(responseCode = "404", description = "Question not found")
    public ResponseEntity<QuestionDto> updateQuestion(@PathVariable UUID id,
                                                      @RequestBody QuestionDto request) {
        validateRequiredQuestionFields(request);
        return ResponseEntity.ok(questionService.updateQuestion(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Patch a question", description = "Partially updates a question")
    @ApiResponse(responseCode = "200", description = "Question patched",
            content = @Content(schema = @Schema(implementation = QuestionDto.class)))
    @ApiResponse(responseCode = "404", description = "Question not found")
    public ResponseEntity<QuestionDto> patchQuestion(@PathVariable UUID id,
                                                     @RequestBody QuestionDto request) {
        return ResponseEntity.ok(questionService.patchQuestion(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a question", description = "Deletes a question permanently")
    @ApiResponse(responseCode = "204", description = "Question deleted")
    @ApiResponse(responseCode = "404", description = "Question not found")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/archive")
    @Operation(summary = "Archive a question", description = "Soft deletes a question by marking it archived")
    @ApiResponse(responseCode = "204", description = "Question archived")
    @ApiResponse(responseCode = "404", description = "Question not found")
    public ResponseEntity<Void> archiveQuestion(@PathVariable UUID id) {
        questionService.softDeleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────────────────────
    // LIST / FILTER
    // ─────────────────────────────────────────────────────────

    @GetMapping
        @Operation(summary = "List questions", description = "Returns paginated questions using the supplied filter criteria")
        @ApiResponse(responseCode = "200", description = "Questions returned")
    public ResponseEntity<Page<QuestionDto>> listQuestions(
            @Parameter(description = "Filter by question type")
            @RequestParam(required = false) QuestionType questionType,
            @Parameter(description = "Filter by difficulty level")
            @RequestParam(required = false) DifficultyLevel difficulty,
            @Parameter(description = "Filter by tags")
            @RequestParam(required = false) Set<String> tags,
            @Parameter(description = "Filter by workflow status")
            @RequestParam(required = false) QuestionStatus status,
            @Parameter(description = "Filter by programming language")
            @RequestParam(required = false) String language,
            @Parameter(description = "Free text search across title and coding question text")
            @RequestParam(required = false) @Size(max = 500) String searchText,
            @Parameter(description = "Return questions created on or after this timestamp")
            @RequestParam(required = false) Instant createdAfter,
            @Parameter(description = "Return questions created on or before this timestamp")
            @RequestParam(required = false) Instant createdBefore,
            @Parameter(description = "Whether deprecated questions should be included")
            @RequestParam(defaultValue = "false") boolean includeDeprecated,
            @Parameter(description = "Zero-based page number")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size, max 100")
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort expression in the format field,direction")
            @RequestParam(defaultValue = "createdAt,desc") String sort) {

        Pageable pageable = buildPageable(page, size, sort);
        QuestionFilterCriteria criteria = QuestionFilterCriteria.builder()
                .questionType(questionType)
            .difficulty(difficulty)
                .tags(tags)
                .status(status)
                .language(language)
                .searchText(searchText)
                .createdAfter(createdAfter)
                .createdBefore(createdBefore)
                .includeDeprecated(includeDeprecated)
                .pageable(pageable)
                .build();
        return ResponseEntity.ok(questionService.listQuestions(criteria));
    }

    // ─────────────────────────────────────────────────────────
    // DRAFT ENDPOINTS
    // ─────────────────────────────────────────────────────────

    @PostMapping("/drafts")
    @Operation(summary = "Create a draft", description = "Saves an in-progress draft for a question")
    @ApiResponse(responseCode = "201", description = "Draft saved",
            content = @Content(schema = @Schema(implementation = QuestionDraftDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid draft payload")
    public ResponseEntity<QuestionDraftDto> saveDraft(@RequestBody QuestionDraftDto draftRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(questionService.saveDraft(draftRequest));
    }

    @PutMapping("/drafts/{draftId}")
    @Operation(summary = "Update a draft", description = "Creates or updates a draft by draft identifier")
    @ApiResponse(responseCode = "200", description = "Draft updated",
            content = @Content(schema = @Schema(implementation = QuestionDraftDto.class)))
    public ResponseEntity<QuestionDraftDto> updateDraft(@PathVariable UUID draftId,
                                                        @RequestBody QuestionDraftDto draftRequest) {
        draftRequest.setId(draftId);
        return ResponseEntity.ok(questionService.saveDraft(draftRequest));
    }

    @GetMapping("/drafts/{draftId}")
    @Operation(summary = "Get a draft", description = "Fetches a draft by draft identifier")
    @ApiResponse(responseCode = "200", description = "Draft returned",
            content = @Content(schema = @Schema(implementation = QuestionDraftDto.class)))
    @ApiResponse(responseCode = "404", description = "Draft not found")
    public ResponseEntity<QuestionDraftDto> getDraft(@PathVariable UUID draftId) {
        return ResponseEntity.ok(questionService.getDraftById(draftId));
    }

    @GetMapping("/{id}/draft")
    @Operation(summary = "Get draft by question", description = "Fetches the latest draft associated with a question")
    @ApiResponse(responseCode = "200", description = "Draft returned",
            content = @Content(schema = @Schema(implementation = QuestionDraftDto.class)))
    @ApiResponse(responseCode = "404", description = "Draft not found")
    public ResponseEntity<QuestionDraftDto> getDraftByQuestionId(@PathVariable UUID id) {
        return ResponseEntity.ok(questionService.getDraftByQuestionId(id));
    }

    @GetMapping("/drafts")
        @Operation(summary = "List drafts by user", description = "Returns paginated drafts created by a specific user")
        @ApiResponse(responseCode = "200", description = "Drafts returned")
    public ResponseEntity<Page<QuestionDraftDto>> getDraftsByUser(
            @Parameter(description = "User identifier that owns the drafts")
            @RequestParam String userId,
            @Parameter(description = "Zero-based page number")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size, max 100")
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(questionService.getDraftsByUserId(userId, pageable));
    }

    @DeleteMapping("/drafts/{draftId}")
    @Operation(summary = "Delete a draft", description = "Deletes a draft by draft identifier")
    @ApiResponse(responseCode = "204", description = "Draft deleted")
    @ApiResponse(responseCode = "404", description = "Draft not found")
    public ResponseEntity<Void> deleteDraft(@PathVariable UUID draftId) {
        questionService.deleteDraft(draftId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/drafts")
    @Operation(summary = "Delete drafts by question", description = "Deletes all drafts associated with a question")
    @ApiResponse(responseCode = "204", description = "Drafts deleted")
    public ResponseEntity<Void> deleteDraftsByQuestion(@PathVariable UUID id) {
        questionService.deleteDraftsByQuestionId(id);
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────

    private Pageable buildPageable(int page, int size, String sort) {
        String[] parts = sort.split(",", 2);
        String field = parts[0].trim();
        Sort.Direction direction = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim()))
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, field));
    }

    private void validateRequiredQuestionFields(QuestionDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        if (isBlank(request.getTitle())) {
            throw new IllegalArgumentException("title is required");
        }
        if (isBlank(request.getCodingQuestion())) {
            throw new IllegalArgumentException("codingQuestion is required");
        }
        if (request.getQuestionType() == null) {
            throw new IllegalArgumentException("questionType is required");
        }
        if (request.getDifficulty() == null) {
            throw new IllegalArgumentException("difficulty is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
