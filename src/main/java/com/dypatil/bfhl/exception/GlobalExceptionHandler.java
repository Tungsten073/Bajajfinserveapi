package com.dypatil.bfhl.exception;

import com.dypatil.bfhl.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Centralised exception handler for all controller-layer exceptions.
 * Stack traces are never included in responses.
 * All error responses follow the {@link ErrorResponse} envelope.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Bean Validation failures on {@code @RequestBody}
     * (e.g., missing or null {@code data} field).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {

        List<String> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        log.warn("Validation failure on {}: {}", req.getRequestURI(), errors);
        return build(HttpStatus.BAD_REQUEST, "Request validation failed", errors, req);
    }

    /**
     * Handles constraint violations at parameter or path-variable level.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest req) {

        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(cv -> cv.getPropertyPath() + ": " + cv.getMessage())
                .collect(Collectors.toList());

        log.warn("Constraint violation on {}: {}", req.getRequestURI(), errors);
        return build(HttpStatus.BAD_REQUEST, "Constraint violation", errors, req);
    }

    /**
     * Handles malformed JSON request bodies.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException ex, HttpServletRequest req) {

        log.warn("Malformed JSON on {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST,
                "Malformed JSON body — please check your request payload", null, req);
    }

    /**
     * Handles type mismatches on method arguments.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest req) {

        log.warn("Type mismatch on {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST,
                "Invalid parameter type: " + ex.getName(), null, req);
    }

    /**
     * Handles domain-level processing exceptions thrown by the service layer.
     */
    @ExceptionHandler(BfhlProcessingException.class)
    public ResponseEntity<ErrorResponse> handleProcessingException(
            BfhlProcessingException ex, HttpServletRequest req) {

        log.error("Processing error on {}: {}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), null, req);
    }

    /**
     * Catch-all — prevents any unhandled exception from leaking a stack trace.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex, HttpServletRequest req) {

        log.error("Unexpected error on {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.", null, req);
    }

    // -------------------------------------------------------------------------
    // Shared builder — eliminates repeated ErrorResponse construction
    // -------------------------------------------------------------------------

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status, String message, List<String> validationErrors,
            HttpServletRequest req) {

        ErrorResponse body = ErrorResponse.builder()
                .success(false)
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .validationErrors(validationErrors)
                .timestamp(LocalDateTime.now())
                .path(req.getRequestURI())
                .build();

        return ResponseEntity.status(status).body(body);
    }
}
