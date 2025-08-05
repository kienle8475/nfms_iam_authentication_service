package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.ApiResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.PaginationResponse;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Utility class for creating standardized API responses
 */
public class ResponseUtils {

    /**
     * Create a successful response with data
     */
    public static <T> ResponseEntity<ApiResponse<T>> success(T data, String message, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.SUCCESS.getValue())
                .statusCode(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Create a successful response with data and pagination
     */
    public static <T> ResponseEntity<ApiResponse<T>> success(T data, String message,
            PaginationResponse pagination, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.SUCCESS.getValue())
                .statusCode(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .pagination(pagination)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Create a successful response with data and metadata
     */
    public static <T> ResponseEntity<ApiResponse<T>> success(T data, String message,
            Map<String, Object> metadata, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.SUCCESS.getValue())
                .statusCode(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .metadata(metadata)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Create a created response (201)
     */
    public static <T> ResponseEntity<ApiResponse<T>> created(T data, String message, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.SUCCESS.getValue())
                .statusCode(HttpStatus.CREATED.value())
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Create an error response
     */
    public static <T> ResponseEntity<ApiResponse<T>> error(String message, List<String> errors,
            HttpStatus status, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.ERROR.getValue())
                .statusCode(status.value())
                .message(message)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.status(status).body(response);
    }

    /**
     * Create an error response with detailed error information
     */
    public static <T> ResponseEntity<ApiResponse<T>> error(String message, List<String> errors,
            Map<String, Object> errorDetails, HttpStatus status, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.ERROR.getValue())
                .statusCode(status.value())
                .message(message)
                .errors(errors)
                .errorDetails(errorDetails)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.status(status).body(response);
    }

    /**
     * Create a warning response
     */
    public static <T> ResponseEntity<ApiResponse<T>> warning(String message, T data,
            HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.WARNING.getValue())
                .statusCode(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Create a no content response (204)
     */
    public static <T> ResponseEntity<ApiResponse<T>> noContent(String message, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.SUCCESS.getValue())
                .statusCode(HttpStatus.NO_CONTENT.value())
                .message(message)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
    }

    /**
     * Create a simple success response without data
     */
    public static <T> ResponseEntity<ApiResponse<T>> success(String message, HttpServletRequest request) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(ApiResponse.Status.SUCCESS.getValue())
                .statusCode(HttpStatus.OK.value())
                .message(message)
                .timestamp(LocalDateTime.now())
                .path(getRequestPath(request))
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Get request path from HttpServletRequest
     */
    private static String getRequestPath(HttpServletRequest request) {
        if (request == null) {
            return "/api/v1";
        }
        return request.getRequestURI();
    }
}
