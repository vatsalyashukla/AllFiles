package com.epam.codevalservice.exception;

public class GenerationFailedException extends AIServiceException {

    public GenerationFailedException(String message) {
        super(message);
    }

    public GenerationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
