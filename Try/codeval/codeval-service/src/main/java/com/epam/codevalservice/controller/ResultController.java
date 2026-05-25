package com.epam.codevalservice.controller;

import com.epam.codevalservice.dto.ResultResponse;
import com.epam.codevalservice.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/results")
@RequiredArgsConstructor
@Tag(name = "Results", description = "Evaluation result retrieval endpoints")
public class ResultController {

    private final ResultService resultService;

    @GetMapping("/{submissionId}")
    @Operation(summary = "Get evaluation result",
               description = "Retrieves the evaluation result for a given submission")
    @ApiResponse(responseCode = "200", description = "Result found")
    @ApiResponse(responseCode = "404", description = "Result not yet available or submission not found")
    @ApiResponse(responseCode = "500", description = "Internal server error")
    public ResponseEntity<ResultResponse> getResult(
            @Parameter(description = "Submission identifier to retrieve result for",
                       example = "sub-789", required = true)
            @PathVariable String submissionId) {
        return ResponseEntity.ok(resultService.getResult(submissionId));
    }
}
