package com.epam.codevalservice.exception;

import com.epam.codevalservice.controller.QuestionController;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.NoSuchElementException;

@RestControllerAdvice(assignableTypes = QuestionController.class)
public class QuestionGlobalExceptionHandler {

        private static final String BAD_REQUEST = "Bad Request";

    @ExceptionHandler(NoSuchElementException.class)
        public ResponseEntity<QuestionErrorResponse> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.NOT_FOUND.value(), "Not Found", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<QuestionErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(), BAD_REQUEST, message));
    }

    @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<QuestionErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(cv -> cv.getPropertyPath() + ": " + cv.getMessage())
                .findFirst()
                .orElse("Constraint violation");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(), BAD_REQUEST, message));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<QuestionErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format("Invalid value '%s' for parameter '%s'", ex.getValue(), ex.getName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                                                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(), BAD_REQUEST, message));
    }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<QuestionErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(), BAD_REQUEST, ex.getMessage()));
        }

    @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<QuestionErrorResponse> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                                                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(), BAD_REQUEST, "Malformed request body"));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
        public ResponseEntity<QuestionErrorResponse> handleMissingParam(MissingServletRequestParameterException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                                                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(), BAD_REQUEST,
                        "Missing required parameter: " + ex.getParameterName()));
    }

    @ExceptionHandler(Exception.class)
        public ResponseEntity<QuestionErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new QuestionErrorResponse(Instant.now(), HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Internal Server Error", "An unexpected error occurred"));
    }
}
