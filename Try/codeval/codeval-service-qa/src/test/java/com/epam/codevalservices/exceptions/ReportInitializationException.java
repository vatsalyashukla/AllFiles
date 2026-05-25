package com.epam.codevalservices.exceptions;

public class ReportInitializationException extends RuntimeException {

    public ReportInitializationException(String message) {
        super(message);
    }

    public ReportInitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}

