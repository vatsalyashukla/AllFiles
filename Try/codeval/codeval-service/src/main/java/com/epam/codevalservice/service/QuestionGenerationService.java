package com.epam.codevalservice.service;

import com.epam.codevalservice.dto.GenerateQuestionRequest;
import com.epam.codevalservice.dto.GeneratedQuestionResponse;

public interface QuestionGenerationService {

    /**
     * Generates an AI-assisted coding question based on the supplied parameters.
     * The result is ephemeral: no data is persisted by this operation.
     *
     * @param request validated generation request
     * @return generated question ready for admin review
     */
    GeneratedQuestionResponse generateQuestion(GenerateQuestionRequest request);
}
