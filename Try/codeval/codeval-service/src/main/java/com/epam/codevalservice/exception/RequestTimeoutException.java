package com.epam.codevalservice.exception;

public class RequestTimeoutException extends AIServiceException {

    public RequestTimeoutException(String message) {
        super(message);
    }
}
