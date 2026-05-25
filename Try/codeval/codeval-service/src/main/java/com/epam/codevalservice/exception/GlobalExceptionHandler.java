package com.epam.codevalservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String ERROR_NOT_FOUND = "NOT_FOUND";
    private static final String ERROR_BAD_REQUEST = "BAD_REQUEST";
    private static final String MESSAGE_VALIDATION_FAILED = "Validation failed";
    private static final String INVALID_REQUEST = "INVALID_REQUEST";
    private static final String ERROR_UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, ERROR_NOT_FOUND, ex.getMessage(), request.getRequestURI(), null, null);
    }

    @ExceptionHandler(DuplicateQuestionException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateQuestion(
            DuplicateQuestionException ex, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "CONFLICT", ex.getMessage(), request.getRequestURI(), null, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "CONFLICT", "Constraint violation", request.getRequestURI(), null, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        List<ViolationDetail> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toViolation)
                .toList();
        return error(HttpStatus.BAD_REQUEST, ERROR_BAD_REQUEST,
                MESSAGE_VALIDATION_FAILED, request.getRequestURI(), null, violations);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        List<ViolationDetail> violations = ex.getConstraintViolations().stream()
                .map(cv -> new ViolationDetail(
                        cv.getPropertyPath().toString(),
                        null,
                        cv.getMessage()))
                .toList();
        return error(HttpStatus.BAD_REQUEST, ERROR_BAD_REQUEST,
                MESSAGE_VALIDATION_FAILED, request.getRequestURI(), null, violations);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex,
                                                               HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, INVALID_REQUEST, ex.getMessage(), request.getRequestURI(), null, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                            HttpServletRequest request) {
        String message = String.format("Invalid value '%s' for parameter '%s'", ex.getValue(), ex.getName());
        return error(HttpStatus.BAD_REQUEST, INVALID_REQUEST, message, request.getRequestURI(), null, null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingRequestParameter(MissingServletRequestParameterException ex,
                                                                       HttpServletRequest request) {
        String message = "Missing required parameter: " + ex.getParameterName();
        return error(HttpStatus.BAD_REQUEST, INVALID_REQUEST, message, request.getRequestURI(), null, null);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleHandlerMethodValidation(HandlerMethodValidationException ex,
                                                                       HttpServletRequest request) {
        String message = ex.getAllErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return error(HttpStatus.BAD_REQUEST, INVALID_REQUEST, message, request.getRequestURI(), null, null);
    }

    @ExceptionHandler(AIServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleAIServiceUnavailable(AIServiceUnavailableException ex,
                                                                    HttpServletRequest request) {
        log.warn("AI service unavailable: {}", ex.getMessage());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Retry-After", "60");
        ErrorResponse body = buildBody(HttpStatus.SERVICE_UNAVAILABLE.value(), "AI_SERVICE_UNAVAILABLE",
                ex.getMessage(), request.getRequestURI(), 60, null);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).headers(headers).body(body);
    }

    @ExceptionHandler(RequestTimeoutException.class)
    public ResponseEntity<ErrorResponse> handleRequestTimeout(RequestTimeoutException ex,
                                                              HttpServletRequest request) {
        log.warn("AI service request timed out: {}", ex.getMessage());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Retry-After", "60");
        ErrorResponse body = buildBody(HttpStatus.REQUEST_TIMEOUT.value(), "REQUEST_TIMEOUT",
                ex.getMessage(), request.getRequestURI(), 60, null);
        return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).headers(headers).body(body);
    }

    @ExceptionHandler(GenerationFailedException.class)
    public ResponseEntity<ErrorResponse> handleGenerationFailed(GenerationFailedException ex,
                                                                HttpServletRequest request) {
        log.error("Question generation failed: {}", ex.getMessage(), ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "GENERATION_FAILED",
                "Question generation failed: " + ex.getMessage(), request.getRequestURI(), null, null);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFound(UsernameNotFoundException ex,
                                                                HttpServletRequest request) {
        log.warn("User not found on {}: {}", request.getRequestURI(), ex.getMessage());
        return error(HttpStatus.NOT_FOUND, ERROR_NOT_FOUND, ex.getMessage(), request.getRequestURI(), null, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex,
                                                            HttpServletRequest request) {
        log.warn("Access denied on {}: {}", request.getRequestURI(), ex.getMessage());
        return error(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access denied", request.getRequestURI(), null, null);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoSuchElementException ex,
                                                        HttpServletRequest request) {
        log.warn("Resource not found on {}: {}", request.getRequestURI(), ex.getMessage());
        return error(HttpStatus.NOT_FOUND, ERROR_NOT_FOUND, ex.getMessage(), request.getRequestURI(), null, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "An unexpected error occurred", request.getRequestURI(), null, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                      HttpServletRequest request) {
        log.warn("Invalid JSON format on {}: {}", request.getRequestURI(), ex.getMessage());
        return error(HttpStatus.BAD_REQUEST, ERROR_BAD_REQUEST,
                "Invalid JSON format in request body", request.getRequestURI(), null, null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupportedException( HttpMediaTypeNotSupportedException ex,
                                                                      HttpServletRequest request) {
        log.warn("Unsupported media type  {}: {}", request.getRequestURI(), ex.getMessage());
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ERROR_UNSUPPORTED_MEDIA_TYPE,
                "Invalid JSON format in request body", request.getRequestURI(), null, null);
    }

    private ViolationDetail toViolation(FieldError fe) {
        return new ViolationDetail(fe.getField(), null, fe.getDefaultMessage());
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String code, String message,
                                                String path, Integer retryAfter, List<ViolationDetail> violations) {
        return ResponseEntity.status(status)
                .body(buildBody(status.value(), code, message, path, retryAfter, violations));
    }

    private ErrorResponse buildBody(Integer status, String code, String message,
                                    String path, Integer retryAfter, List<ViolationDetail> violations) {
        return new ErrorResponse(status, code, message, LocalDateTime.now(), path, retryAfter, violations);
    }
}
