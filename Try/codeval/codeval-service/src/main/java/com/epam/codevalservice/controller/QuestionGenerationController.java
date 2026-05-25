package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.GenerateQuestionRequest;
import com.epam.codevalservice.dto.GeneratedQuestionResponse;
import com.epam.codevalservice.exception.ErrorResponse;
import com.epam.codevalservice.service.QuestionGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Question Generation", description = "AI-assisted coding question generation for admin bootstrap workflow")
@RestController
@RequestMapping("/api/v1/question")
@RequiredArgsConstructor
@Slf4j
public class QuestionGenerationController {

    private final QuestionGenerationService questionGenerationService;

    @Operation(
            summary = "Generate an AI-assisted coding question",
            description = "Invokes the external AI service to generate a coding question from the supplied parameters. "
                    + "The result is returned for review only — no data is persisted by this endpoint. "
                    + "The response is directly consumable by the existing question workflow."
    )
    @ApiResponse(responseCode = "200", description = "Question generated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = GeneratedQuestionResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid request parameters",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "408", description = "AI service request timed out",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "AI service temporarily unavailable",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "500", description = "Question generation failed",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/generate",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GeneratedQuestionResponse> generateQuestion(
            @Parameter(description = "Generation parameters", required = true)
            @RequestBody @Valid GenerateQuestionRequest request) {

        log.info("Received question generation request: topic={}, difficulty={}, numberOfTestCases={}",
                request.getTopic(), request.getDifficulty(), request.getNumberOfTestCases());

        GeneratedQuestionResponse response = questionGenerationService.generateQuestion(request);
        return ResponseEntity.ok(response);
    }
}
