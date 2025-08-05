package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pagination information for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class PaginationResponse {

    /**
     * Current page number (1-based)
     */
    private int currentPage;

    /**
     * Number of items per page
     */
    private int pageSize;

    /**
     * Total number of items
     */
    private long totalItems;

    /**
     * Total number of pages
     */
    private int totalPages;

    /**
     * Whether there is a next page
     */
    private boolean hasNext;

    /**
     * Whether there is a previous page
     */
    private boolean hasPrevious;

    /**
     * Next page number (null if no next page)
     */
    @JsonInclude(Include.NON_NULL)
    private Integer nextPage;

    /**
     * Previous page number (null if no previous page)
     */
    @JsonInclude(Include.NON_NULL)
    private Integer previousPage;

    /**
     * Starting index of current page (0-based)
     */
    private long startIndex;

    /**
     * Ending index of current page (0-based)
     */
    private long endIndex;

    /**
     * Calculate pagination information
     */
    public static PaginationResponse of(int currentPage, int pageSize, long totalItems) {
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        long startIndex = (long) (currentPage - 1) * pageSize;
        long endIndex = Math.min(startIndex + pageSize - 1, totalItems - 1);

        return PaginationResponse.builder()
                .currentPage(currentPage)
                .pageSize(pageSize)
                .totalItems(totalItems)
                .totalPages(totalPages)
                .hasNext(currentPage < totalPages)
                .hasPrevious(currentPage > 1)
                .nextPage(currentPage < totalPages ? currentPage + 1 : null)
                .previousPage(currentPage > 1 ? currentPage - 1 : null)
                .startIndex(startIndex)
                .endIndex(endIndex)
                .build();
    }
}
