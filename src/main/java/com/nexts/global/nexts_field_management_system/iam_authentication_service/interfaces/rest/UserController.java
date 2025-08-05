package com.nexts.global.nexts_field_management_system.iam_authentication_service.interfaces.rest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.ApiResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.PaginationResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils.PaginationUtils;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils.ResponseUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Users", description = "User management APIs")
public class UserController {

    /**
     * Get users with pagination
     */
    @GetMapping
    @Operation(summary = "Get users", description = "Get paginated list of users")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUsers(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {

        log.info("Get users request - page: {}, size: {}", page, size);

        // Validate and normalize pagination parameters
        int normalizedPage = PaginationUtils.normalizePageNumber(page);
        int normalizedSize = PaginationUtils.normalizePageSize(size);

        // Simulate paginated data
        List<Map<String, Object>> users = new ArrayList<>();
        for (int i = 0; i < normalizedSize; i++) {
            Map<String, Object> user = new HashMap<>();
            user.put("id", normalizedPage * normalizedSize + i + 1);
            user.put("email", "user" + (normalizedPage * normalizedSize + i + 1) + "@example.com");
            user.put("name", "User " + (normalizedPage * normalizedSize + i + 1));
            user.put("status", "ACTIVE");
            users.add(user);
        }

        // Simulate total count (100 users total)
        long totalItems = 100;
        PaginationResponse pagination = PaginationResponse.of(normalizedPage + 1, normalizedSize, totalItems);

        return ResponseUtils.success(users, "Users retrieved successfully", pagination, request);
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Get user details by user ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserById(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id,
            HttpServletRequest request) {

        log.info("Get user request - id: {}", id);

        // Simulate user data
        Map<String, Object> user = new HashMap<>();
        user.put("id", id);
        user.put("email", "user" + id + "@example.com");
        user.put("name", "User " + id);
        user.put("status", "ACTIVE");
        user.put("createdAt", "2024-01-01T00:00:00Z");
        user.put("lastLogin", "2024-01-15T10:30:00Z");

        return ResponseUtils.success(user, "User retrieved successfully", request);
    }

    /**
     * Get user statistics
     */
    @GetMapping("/statistics")
    @Operation(summary = "Get user statistics", description = "Get user statistics with metadata")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStatistics(HttpServletRequest request) {

        log.info("Get user statistics request");

        // Simulate statistics data
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalUsers", 100);
        statistics.put("activeUsers", 85);
        statistics.put("inactiveUsers", 15);
        statistics.put("newUsersThisMonth", 10);

        // Add metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("lastUpdated", "2024-01-15T12:00:00Z");
        metadata.put("dataSource", "Database");
        metadata.put("refreshInterval", "5 minutes");

        return ResponseUtils.success(statistics, "User statistics retrieved successfully", metadata, request);
    }

    /**
     * Get user with warning (demo warning response)
     */
    @GetMapping("/{id}/warning")
    @Operation(summary = "Get user with warning", description = "Get user with warning message")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserWithWarning(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id,
            HttpServletRequest request) {

        log.info("Get user with warning request - id: {}", id);

        // Simulate user data
        Map<String, Object> user = new HashMap<>();
        user.put("id", id);
        user.put("email", "user" + id + "@example.com");
        user.put("name", "User " + id);
        user.put("status", "ACTIVE");
        user.put("warning", "User has not logged in for 30 days");

        return ResponseUtils.warning("User retrieved with warning", user, request);
    }
}
