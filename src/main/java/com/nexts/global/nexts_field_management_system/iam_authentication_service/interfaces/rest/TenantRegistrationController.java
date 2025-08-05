package com.nexts.global.nexts_field_management_system.iam_authentication_service.interfaces.rest;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service.TenantRegistrationService;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.TenantRegistration;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.ApiResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.EmailVerificationRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.PaginationResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.TenantRegistrationRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.TenantRegistrationResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.TenantRegistrationStatusResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils.PaginationUtils;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils.ResponseUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controller for tenant registration operations
 */
@RestController
@RequestMapping("/api/v1/tenant-registration")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Tenant Registration", description = "APIs for tenant registration and management")
public class TenantRegistrationController {

    private final TenantRegistrationService tenantRegistrationService;

    /**
     * Register a new tenant (Public endpoint)
     */
    @PostMapping("/register")
    @Operation(summary = "Register new tenant", description = "Register a new tenant with email verification")
    public ResponseEntity<ApiResponse<TenantRegistrationResponse>> registerTenant(
            @Valid @RequestBody TenantRegistrationRequest request,
            HttpServletRequest httpRequest) {

        log.info("Tenant registration request received for company: {}", request.getCompanyName());

        try {
            TenantRegistrationResponse response = tenantRegistrationService.registerTenant(request);
            return ResponseUtils.created(response, "Tenant registration created successfully", httpRequest);
        } catch (Exception e) {
            log.error("Tenant registration failed for company: {}", request.getCompanyName(), e);
            throw e;
        }
    }

    /**
     * Verify email with verification code (Public endpoint)
     */
    @PostMapping("/verify")
    @Operation(summary = "Verify email", description = "Verify email with verification code")
    public ResponseEntity<ApiResponse<TenantRegistrationResponse>> verifyEmail(
            @Valid @RequestBody EmailVerificationRequest request,
            HttpServletRequest httpRequest) {

        log.info("Email verification request received for registration: {}", request.getRegistrationId());

        try {
            TenantRegistrationResponse response = tenantRegistrationService.verifyEmail(request);
            return ResponseUtils.success(response, "Email verified successfully", httpRequest);
        } catch (Exception e) {
            log.error("Email verification failed for registration: {}", request.getRegistrationId(), e);
            throw e;
        }
    }

    /**
     * Get registration status (Public endpoint)
     */
    @GetMapping("/status/{registrationId}")
    @Operation(summary = "Get registration status", description = "Get the status of a tenant registration")
    public ResponseEntity<ApiResponse<TenantRegistrationStatusResponse>> getRegistrationStatus(
            @PathVariable String registrationId,
            HttpServletRequest httpRequest) {

        log.info("Registration status request received for: {}", registrationId);

        try {
            TenantRegistrationStatusResponse response = tenantRegistrationService.getRegistrationStatus(registrationId);
            return ResponseUtils.success(response, "Registration status retrieved successfully", httpRequest);
        } catch (Exception e) {
            log.error("Failed to get registration status for: {}", registrationId, e);
            throw e;
        }
    }

    /**
     * Resend verification code (Public endpoint)
     */
    @PostMapping("/resend-verification/{registrationId}")
    @Operation(summary = "Resend verification code", description = "Resend verification code to email")
    public ResponseEntity<ApiResponse<TenantRegistrationResponse>> resendVerificationCode(
            @PathVariable String registrationId,
            HttpServletRequest httpRequest) {

        log.info("Resend verification code request received for: {}", registrationId);

        try {
            TenantRegistrationResponse response = tenantRegistrationService.resendVerificationCode(registrationId);
            return ResponseUtils.success(response, "Verification code resent successfully", httpRequest);
        } catch (Exception e) {
            log.error("Failed to resend verification code for: {}", registrationId, e);
            throw e;
        }
    }

    // ========== SYSTEM ADMIN ENDPOINTS ==========
    /**
     * Get all registrations with pagination (System Admin only)
     */
    @GetMapping("/admin/registrations")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Get all registrations", description = "Get all tenant registrations with pagination (System Admin only)")
    public ResponseEntity<ApiResponse<List<TenantRegistrationStatusResponse>>> getAllRegistrations(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpRequest) {

        log.info("Get all registrations request - page: {}, size: {}", page, size);

        try {
            int normalizedPage = PaginationUtils.normalizePageNumber(page);
            int normalizedSize = PaginationUtils.normalizePageSize(size);
            Pageable pageable = PaginationUtils.createPageable(normalizedPage, normalizedSize);

            Page<TenantRegistrationStatusResponse> registrations = tenantRegistrationService.getAllRegistrations(pageable);
            PaginationResponse pagination = PaginationUtils.fromPage(registrations);

            return ResponseUtils.success(registrations.getContent(), "Registrations retrieved successfully",
                    pagination, httpRequest);
        } catch (Exception e) {
            log.error("Failed to get all registrations", e);
            throw e;
        }
    }

    /**
     * Get registrations by status (System Admin only)
     */
    @GetMapping("/admin/registrations/status/{status}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Get registrations by status", description = "Get tenant registrations by status (System Admin only)")
    public ResponseEntity<ApiResponse<List<TenantRegistrationStatusResponse>>> getRegistrationsByStatus(
            @PathVariable TenantRegistration.RegistrationStatus status,
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpRequest) {

        log.info("Get registrations by status request - status: {}, page: {}, size: {}", status, page, size);

        try {
            int normalizedPage = PaginationUtils.normalizePageNumber(page);
            int normalizedSize = PaginationUtils.normalizePageSize(size);
            Pageable pageable = PaginationUtils.createPageable(normalizedPage, normalizedSize);

            Page<TenantRegistrationStatusResponse> registrations = tenantRegistrationService.getRegistrationsByStatus(status, pageable);
            PaginationResponse pagination = PaginationUtils.fromPage(registrations);

            return ResponseUtils.success(registrations.getContent(), "Registrations retrieved successfully",
                    pagination, httpRequest);
        } catch (Exception e) {
            log.error("Failed to get registrations by status: {}", status, e);
            throw e;
        }
    }

    /**
     * Get registrations needing review (System Admin only)
     */
    @GetMapping("/admin/registrations/review")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Get registrations needing review", description = "Get verified registrations that need admin review (System Admin only)")
    public ResponseEntity<ApiResponse<List<TenantRegistrationStatusResponse>>> getRegistrationsNeedingReview(
            HttpServletRequest httpRequest) {

        log.info("Get registrations needing review request");

        try {
            List<TenantRegistrationStatusResponse> registrations = tenantRegistrationService.getRegistrationsNeedingReview();
            return ResponseUtils.success(registrations, "Registrations needing review retrieved successfully", httpRequest);
        } catch (Exception e) {
            log.error("Failed to get registrations needing review", e);
            throw e;
        }
    }

    /**
     * Approve tenant registration (System Admin only)
     */
    @PostMapping("/admin/registrations/{registrationId}/approve")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Approve registration", description = "Approve a tenant registration (System Admin only)")
    public ResponseEntity<ApiResponse<TenantRegistrationResponse>> approveRegistration(
            @PathVariable String registrationId,
            @RequestParam(required = false) String adminNotes,
            @RequestParam String approvedBy,
            HttpServletRequest httpRequest) {

        log.info("Approve registration request received for: {} by: {}", registrationId, approvedBy);

        try {
            TenantRegistrationResponse response = tenantRegistrationService.approveRegistration(registrationId, adminNotes, approvedBy);
            return ResponseUtils.success(response, "Registration approved successfully", httpRequest);
        } catch (Exception e) {
            log.error("Failed to approve registration: {}", registrationId, e);
            throw e;
        }
    }

    /**
     * Reject tenant registration (System Admin only)
     */
    @PostMapping("/admin/registrations/{registrationId}/reject")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Reject registration", description = "Reject a tenant registration (System Admin only)")
    public ResponseEntity<ApiResponse<TenantRegistrationResponse>> rejectRegistration(
            @PathVariable String registrationId,
            @RequestParam String rejectionReason,
            @RequestParam String rejectedBy,
            HttpServletRequest httpRequest) {

        log.info("Reject registration request received for: {} by: {}", registrationId, rejectedBy);

        try {
            TenantRegistrationResponse response = tenantRegistrationService.rejectRegistration(registrationId, rejectionReason, rejectedBy);
            return ResponseUtils.success(response, "Registration rejected successfully", httpRequest);
        } catch (Exception e) {
            log.error("Failed to reject registration: {}", registrationId, e);
            throw e;
        }
    }

    /**
     * Get registration statistics (System Admin only)
     */
    @GetMapping("/admin/statistics")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Get registration statistics", description = "Get statistics about tenant registrations (System Admin only)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRegistrationStatistics(
            HttpServletRequest httpRequest) {

        log.info("Get registration statistics request");

        try {
            // TODO: Implement statistics calculation
            Map<String, Object> statistics = Map.of(
                    "totalRegistrations", 0,
                    "pendingVerification", 0,
                    "verified", 0,
                    "approved", 0,
                    "rejected", 0,
                    "expired", 0
            );

            return ResponseUtils.success(statistics, "Registration statistics retrieved successfully", httpRequest);
        } catch (Exception e) {
            log.error("Failed to get registration statistics", e);
            throw e;
        }
    }

    /**
     * Clean up expired registrations (System Admin only)
     */
    @PostMapping("/admin/cleanup")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Clean up expired registrations", description = "Clean up expired registrations (System Admin only)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cleanupExpiredRegistrations(
            HttpServletRequest httpRequest) {

        log.info("Cleanup expired registrations request");

        try {
            tenantRegistrationService.cleanupExpiredRegistrations();
            Map<String, Object> result = Map.of("message", "Expired registrations cleaned up successfully");
            return ResponseUtils.success(result, "Cleanup completed successfully", httpRequest);
        } catch (Exception e) {
            log.error("Failed to cleanup expired registrations", e);
            throw e;
        }
    }
}
