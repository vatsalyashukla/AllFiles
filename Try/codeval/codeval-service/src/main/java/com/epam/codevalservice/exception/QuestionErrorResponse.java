package com.epam.codevalservice.exception;

import java.time.Instant;

public record QuestionErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message
) {}
