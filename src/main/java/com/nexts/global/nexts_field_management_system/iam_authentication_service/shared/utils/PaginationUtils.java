package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.PaginationResponse;

/**
 * Utility class for pagination operations
 */
public class PaginationUtils {

    /**
     * Create Pageable from page and size parameters
     */
    public static Pageable createPageable(int page, int size) {
        return PageRequest.of(page, size);
    }

    /**
     * Create Pageable with sorting
     */
    public static Pageable createPageable(int page, int size, Sort sort) {
        return PageRequest.of(page, size, sort);
    }

    /**
     * Create Pageable with sorting by field and direction
     */
    public static Pageable createPageable(int page, int size, String sortBy, String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        return PageRequest.of(page, size, sort);
    }

    /**
     * Convert Spring Data Page to PaginationResponse
     */
    public static <T> PaginationResponse fromPage(Page<T> page) {
        return PaginationResponse.of(
                page.getNumber() + 1, // Convert to 1-based
                page.getSize(),
                page.getTotalElements()
        );
    }

    /**
     * Validate pagination parameters
     */
    public static void validatePaginationParams(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number must be non-negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        if (size > 100) {
            throw new IllegalArgumentException("Page size cannot exceed 100");
        }
    }

    /**
     * Get default page size
     */
    public static int getDefaultPageSize() {
        return 10;
    }

    /**
     * Get maximum page size
     */
    public static int getMaxPageSize() {
        return 100;
    }

    /**
     * Normalize page size to be within limits
     */
    public static int normalizePageSize(int size) {
        if (size <= 0) {
            return getDefaultPageSize();
        }
        return Math.min(size, getMaxPageSize());
    }

    /**
     * Normalize page number to be non-negative
     */
    public static int normalizePageNumber(int page) {
        return Math.max(0, page);
    }
}
