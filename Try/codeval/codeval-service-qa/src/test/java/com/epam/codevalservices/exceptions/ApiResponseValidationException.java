package com.epam.codevalservices.exceptions;

public class ApiResponseValidationException extends RuntimeException {

    public ApiResponseValidationException(String message) {
        super(message);
    }

    public ApiResponseValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

