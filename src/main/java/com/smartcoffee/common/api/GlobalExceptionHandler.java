package com.smartcoffee.common.api;

import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.common.exception.BusinessException;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ApiErrorResponse> business(BusinessException ex) {
        return ResponseEntity.status(ex.status())
                .body(ApiErrorResponse.of(ex.code(), ex.getMessage(), List.of(), CorrelationContext.requestId()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException ex) {
        var details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ValidationError(e.getField(), "INVALID_VALUE", e.getDefaultMessage())).toList();
        return ResponseEntity.badRequest().body(ApiErrorResponse.of("VALIDATION_ERROR", "Request validation failed",
                details, CorrelationContext.requestId()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiErrorResponse> constraint(ConstraintViolationException ex) {
        return ResponseEntity.badRequest().body(ApiErrorResponse.of("VALIDATION_ERROR", "Request validation failed",
                List.of(), CorrelationContext.requestId()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> unexpected(Exception ex) {
        return ResponseEntity.status(500).body(ApiErrorResponse.of("INTERNAL_ERROR", "An unexpected error occurred",
                List.of(), CorrelationContext.requestId()));
    }
}
