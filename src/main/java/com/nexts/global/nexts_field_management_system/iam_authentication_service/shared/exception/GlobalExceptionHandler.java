package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.ApiResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils.ResponseUtils;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
@Hidden
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(AuthenticationException ex,
            HttpServletRequest request) {
        log.error("Authentication error: {}", ex.getMessage());

        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());

        return ResponseUtils.error("Authentication Failed", errors, HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex,
            HttpServletRequest request) {
        log.error("Business error: {}", ex.getMessage());

        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());

        return ResponseUtils.error("Business Rule Violation", errors, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        log.error("Validation error: {}", ex.getMessage());

        List<String> errors = new ArrayList<>();
        Map<String, Object> errorDetails = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.add(fieldName + ": " + errorMessage);
            errorDetails.put(fieldName, errorMessage);
        });

        return ResponseUtils.error("Validation Failed", errors, errorDetails, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);

        List<String> errors = new ArrayList<>();
        errors.add("An unexpected error occurred");

        return ResponseUtils.error("Internal Server Error", errors, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

}
