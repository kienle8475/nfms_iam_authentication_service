package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard API Response wrapper for all REST endpoints
 *
 * @param <T> Type of the data payload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * Response status: SUCCESS, ERROR, WARNING
     */
    private String status;

    /**
     * HTTP status code
     */
    private int statusCode;

    /**
     * Human-readable message
     */
    private String message;

    /**
     * Response data payload
     */
    private T data;

    /**
     * List of error messages (for validation errors)
     */
    @JsonInclude(Include.NON_EMPTY)
    private List<String> errors;

    /**
     * Detailed error information
     */
    @JsonInclude(Include.NON_EMPTY)
    private Map<String, Object> errorDetails;

    /**
     * Pagination information
     */
    @JsonInclude(Include.NON_NULL)
    private PaginationResponse pagination;

    /**
     * Additional metadata
     */
    @JsonInclude(Include.NON_EMPTY)
    private Map<String, Object> metadata;

    /**
     * Response timestamp
     */
    private LocalDateTime timestamp;

    /**
     * Request path
     */
    private String path;

    /**
     * Response status enum
     */
    public enum Status {
        SUCCESS("SUCCESS"),
        ERROR("ERROR"),
        WARNING("WARNING");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
}
