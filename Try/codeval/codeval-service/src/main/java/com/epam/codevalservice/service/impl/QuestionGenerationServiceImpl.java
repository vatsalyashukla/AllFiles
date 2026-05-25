package com.epam.codevalservice.service.impl;

import com.epam.codevalservice.dto.GenerateQuestionRequest;
import com.epam.codevalservice.dto.GeneratedQuestionResponse;
import com.epam.codevalservice.integration.AIServiceAdapter;
import com.epam.codevalservice.service.QuestionGenerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionGenerationServiceImpl implements QuestionGenerationService {

    private final AIServiceAdapter aiServiceAdapter;

    @Override
    public GeneratedQuestionResponse generateQuestion(GenerateQuestionRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        log.info("Generating question: topic={}, difficulty={}, numberOfTestCases={}",
                request.getTopic(), request.getDifficulty(), request.getNumberOfTestCases());

        GeneratedQuestionResponse response = aiServiceAdapter.generateQuestion(request);

        log.info("Question proxied successfully: validationResult={}, confidenceScore={}",
                response.getValidationResult(), response.getConfidenceScore());
        return response;
    }
}

