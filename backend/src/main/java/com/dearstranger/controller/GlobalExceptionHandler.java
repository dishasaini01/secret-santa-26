package com.dearstranger.controller;

import com.dearstranger.dto.ApiErrorResponse;
import com.dearstranger.service.exception.DuplicateSubmissionException;
import com.dearstranger.service.exception.InvalidLetterException;
import com.dearstranger.service.exception.ResourceNotFoundException;
import com.dearstranger.service.exception.SubmissionsClosedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("Please check the fields and try again.");
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    @ExceptionHandler(InvalidLetterException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidLetter(InvalidLetterException ex) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_LETTER", ex.getMessage());
    }

    @ExceptionHandler(DuplicateSubmissionException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicate(DuplicateSubmissionException ex) {
        return build(HttpStatus.CONFLICT, "DUPLICATE_EMAIL", ex.getMessage());
    }

    @ExceptionHandler(SubmissionsClosedException.class)
    public ResponseEntity<ApiErrorResponse> handleClosed(SubmissionsClosedException ex) {
        return build(HttpStatus.GONE, "SUBMISSIONS_CLOSED", ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorResponse> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        HttpStatus resolved = status != null ? status : HttpStatus.BAD_REQUEST;
        return build(resolved, resolved.name(), ex.getReason() != null ? ex.getReason() : "Request rejected.");
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(code, message, Instant.now()));
    }
}
