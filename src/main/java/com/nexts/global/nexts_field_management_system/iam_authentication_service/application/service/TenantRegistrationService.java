package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.TenantRegistration;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.TenantRegistrationRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.EmailVerificationRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.TenantRegistrationRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.TenantRegistrationResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.TenantRegistrationStatusResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception.BusinessException;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.service.LoggingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for tenant registration operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TenantRegistrationService {

    private final TenantRegistrationRepository tenantRegistrationRepository;
    private final LoggingService loggingService;
    private final EmailService emailService;

    /**
     * Register a new tenant
     */
    public TenantRegistrationResponse registerTenant(TenantRegistrationRequest request) {
        log.info("Processing tenant registration for {}", request.getTenantName());

        // Validate admin email uniqueness
        if (tenantRegistrationRepository.existsByAdminEmail(request.getAdminEmail())) {
            throw new BusinessException("Admin email already registered: " + request.getAdminEmail());
        }

        // Generate registration ID and verification code
        String registrationId = generateRegistrationId();
        String verificationCode = generateVerificationCode();

        // Create tenant registration
        TenantRegistration registration = TenantRegistration.builder()
                .registrationId(registrationId)
                .tenantName(request.getTenantName())
                .description(request.getDescription())
                .adminFirstName(request.getAdminFirstName())
                .adminLastName(request.getAdminLastName())
                .adminEmail(request.getAdminEmail())
                .adminPhone(request.getAdminPhone())
                .companyName(request.getCompanyName())
                .companyAddress(request.getCompanyAddress())
                .companyCity(request.getCompanyCity())
                .companyState(request.getCompanyState())
                .companyPostalCode(request.getCompanyPostalCode())
                .companyCountry(request.getCompanyCountry())
                .companyPhone(request.getCompanyPhone())
                .companyWebsite(request.getCompanyWebsite())
                .subscriptionPlan(request.getSubscriptionPlan())
                .maxUsers(request.getMaxUsers())
                .maxStorageGB(request.getMaxStorageGB())
                .verificationCode(verificationCode)
                .status(TenantRegistration.RegistrationStatus.PENDING_VERIFICATION)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        // Save registration
        TenantRegistration savedRegistration = tenantRegistrationRepository.save(registration);

        // Send verification email
        try {
            emailService.sendTenantRegistrationVerificationEmail(
                    request.getAdminEmail(),
                    request.getAdminFirstName(),
                    registrationId,
                    verificationCode,
                    request.getTenantName(),
                    "en" // Default to English, can be enhanced to detect locale from request
            );
            loggingService.logBusinessEvent("TENANT_REGISTRATION_CREATED", "TenantRegistration",
                    registrationId, "Verification email sent");
        } catch (Exception e) {
            log.error("Failed to send verification email for registration: {}", registrationId, e);
            // Don't fail the registration, just log the error
        }

        return TenantRegistrationResponse.builder()
                .registrationId(registrationId)
                .tenantName(request.getTenantName())
                .adminEmail(request.getAdminEmail())
                .status(savedRegistration.getStatus().name())
                .createdAt(savedRegistration.getCreatedAt())
                .expiresAt(savedRegistration.getExpiresAt())
                .message("Registration created successfully. Please check your email for verification code.")
                .build();
    }

    /**
     * Verify email with verification code
     */
    public TenantRegistrationResponse verifyEmail(EmailVerificationRequest request) {
        log.info("Verifying email for registration: {}", request.getRegistrationId());

        TenantRegistration registration = tenantRegistrationRepository
                .findByRegistrationId(request.getRegistrationId())
                .orElseThrow(() -> new BusinessException("Registration not found: " + request.getRegistrationId()));

        // Check if registration is expired
        if (registration.isExpired()) {
            registration.setStatus(TenantRegistration.RegistrationStatus.EXPIRED);
            tenantRegistrationRepository.save(registration);
            throw new BusinessException("Registration has expired. Please register again.");
        }

        // Check if registration can be verified
        if (!registration.canVerify()) {
            throw new BusinessException("Registration cannot be verified. Status: " + registration.getStatus());
        }

        // Verify code
        if (!registration.getVerificationCode().equals(request.getVerificationCode())) {
            registration.setVerificationAttempts(registration.getVerificationAttempts() + 1);
            tenantRegistrationRepository.save(registration);

            if (registration.getVerificationAttempts() >= registration.getMaxVerificationAttempts()) {
                registration.setStatus(TenantRegistration.RegistrationStatus.REJECTED);
                registration.setRejectionReason("Too many verification attempts");
                registration.setRejectedAt(LocalDateTime.now());
                tenantRegistrationRepository.save(registration);
                throw new BusinessException("Too many verification attempts. Registration rejected.");
            }

            throw new BusinessException("Invalid verification code. Attempts remaining: "
                    + (registration.getMaxVerificationAttempts() - registration.getVerificationAttempts()));
        }

        // Mark as verified
        registration.setStatus(TenantRegistration.RegistrationStatus.VERIFIED);
        registration.setVerifiedAt(LocalDateTime.now());
        registration.setExpiresAt(LocalDateTime.now().plusDays(7)); // Extend expiration for admin review
        TenantRegistration savedRegistration = tenantRegistrationRepository.save(registration);

        loggingService.logBusinessEvent("TENANT_REGISTRATION_VERIFIED", "TenantRegistration",
                request.getRegistrationId(), "Email verified successfully");

        return TenantRegistrationResponse.builder()
                .registrationId(registration.getRegistrationId())
                .tenantName(registration.getTenantName())
                .tenantDomain(registration.getTenantDomain())
                .adminEmail(registration.getAdminEmail())
                .status(savedRegistration.getStatus().name())
                .createdAt(savedRegistration.getCreatedAt())
                .expiresAt(savedRegistration.getExpiresAt())
                .message("Email verified successfully. Your registration is now pending admin approval.")
                .build();
    }

    /**
     * Get registration status
     */
    @Transactional(readOnly = true)
    public TenantRegistrationStatusResponse getRegistrationStatus(String registrationId) {
        TenantRegistration registration = tenantRegistrationRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() -> new BusinessException("Registration not found: " + registrationId));

        return TenantRegistrationStatusResponse.builder()
                .registrationId(registration.getRegistrationId())
                .tenantName(registration.getTenantName())
                .adminEmail(registration.getAdminEmail())
                .adminName(registration.getAdminFirstName() + " " + registration.getAdminLastName())
                .companyName(registration.getCompanyName())
                .status(registration.getStatus().name())
                .subscriptionPlan(registration.getSubscriptionPlan())
                .maxUsers(registration.getMaxUsers())
                .maxStorageGB(registration.getMaxStorageGB())
                .createdAt(registration.getCreatedAt())
                .verifiedAt(registration.getVerifiedAt())
                .approvedAt(registration.getApprovedAt())
                .expiresAt(registration.getExpiresAt())
                .adminNotes(registration.getAdminNotes())
                .rejectionReason(registration.getRejectionReason())
                .build();
    }

    /**
     * Approve tenant registration (System Admin only)
     */
    public TenantRegistrationResponse approveRegistration(String registrationId, String adminNotes, String approvedBy) {
        log.info("Approving tenant registration: {} by admin: {}", registrationId, approvedBy);

        TenantRegistration registration = tenantRegistrationRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() -> new BusinessException("Registration not found: " + registrationId));

        if (registration.getStatus() != TenantRegistration.RegistrationStatus.VERIFIED) {
            throw new BusinessException("Registration must be verified before approval. Current status: " + registration.getStatus());
        }

        // TODO: Create actual tenant and admin user here
        // For now, just mark as approved
        registration.setStatus(TenantRegistration.RegistrationStatus.APPROVED);
        registration.setApprovedAt(LocalDateTime.now());
        registration.setApprovedBy(approvedBy);
        registration.setAdminNotes(adminNotes);
        TenantRegistration savedRegistration = tenantRegistrationRepository.save(registration);

        // Send approval email
        try {
            emailService.sendTenantRegistrationApprovalEmail(
                    registration.getAdminEmail(),
                    registration.getAdminFirstName(),
                    registration.getTenantName(),
                    registration.getTenantDomain(),
                    "en" // Default to English, can be enhanced to detect locale from request
            );
        } catch (Exception e) {
            log.error("Failed to send approval email for registration: {}", registrationId, e);
        }

        loggingService.logBusinessEvent("TENANT_REGISTRATION_APPROVED", "TenantRegistration",
                registrationId, "Approved by: " + approvedBy);

        return TenantRegistrationResponse.builder()
                .registrationId(registration.getRegistrationId())
                .tenantName(registration.getTenantName())
                .tenantDomain(registration.getTenantDomain())
                .adminEmail(registration.getAdminEmail())
                .status(savedRegistration.getStatus().name())
                .createdAt(savedRegistration.getCreatedAt())
                .expiresAt(savedRegistration.getExpiresAt())
                .message("Registration approved successfully.")
                .build();
    }

    /**
     * Reject tenant registration (System Admin only)
     */
    public TenantRegistrationResponse rejectRegistration(String registrationId, String rejectionReason, String rejectedBy) {
        log.info("Rejecting tenant registration: {} by admin: {}", registrationId, rejectedBy);

        TenantRegistration registration = tenantRegistrationRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() -> new BusinessException("Registration not found: " + registrationId));

        if (registration.getStatus() == TenantRegistration.RegistrationStatus.APPROVED) {
            throw new BusinessException("Cannot reject an already approved registration");
        }

        registration.setStatus(TenantRegistration.RegistrationStatus.REJECTED);
        registration.setRejectedAt(LocalDateTime.now());
        registration.setRejectedBy(rejectedBy);
        registration.setRejectionReason(rejectionReason);
        TenantRegistration savedRegistration = tenantRegistrationRepository.save(registration);

        // Send rejection email
        try {
            emailService.sendTenantRegistrationRejectionEmail(
                    registration.getAdminEmail(),
                    registration.getAdminFirstName(),
                    registration.getTenantName(),
                    rejectionReason,
                    "en" // Default to English, can be enhanced to detect locale from request
            );
        } catch (Exception e) {
            log.error("Failed to send rejection email for registration: {}", registrationId, e);
        }

        loggingService.logBusinessEvent("TENANT_REGISTRATION_REJECTED", "TenantRegistration",
                registrationId, "Rejected by: " + rejectedBy + ", Reason: " + rejectionReason);

        return TenantRegistrationResponse.builder()
                .registrationId(registration.getRegistrationId())
                .tenantName(registration.getTenantName())
                .tenantDomain(registration.getTenantDomain())
                .adminEmail(registration.getAdminEmail())
                .status(savedRegistration.getStatus().name())
                .createdAt(savedRegistration.getCreatedAt())
                .expiresAt(savedRegistration.getExpiresAt())
                .message("Registration rejected: " + rejectionReason)
                .build();
    }

    /**
     * Get all registrations with pagination (System Admin only)
     */
    @Transactional(readOnly = true)
    public Page<TenantRegistrationStatusResponse> getAllRegistrations(Pageable pageable) {
        Page<TenantRegistration> registrations = tenantRegistrationRepository.findAll(pageable);
        return registrations.map(this::mapToStatusResponse);
    }

    /**
     * Get registrations by status (System Admin only)
     */
    @Transactional(readOnly = true)
    public Page<TenantRegistrationStatusResponse> getRegistrationsByStatus(
            TenantRegistration.RegistrationStatus status, Pageable pageable) {
        Page<TenantRegistration> registrations = tenantRegistrationRepository.findByStatus(status, pageable);
        return registrations.map(this::mapToStatusResponse);
    }

    /**
     * Get registrations needing review (System Admin only)
     */
    @Transactional(readOnly = true)
    public List<TenantRegistrationStatusResponse> getRegistrationsNeedingReview() {
        List<TenantRegistration> registrations = tenantRegistrationRepository.findRegistrationsNeedingReview();
        return registrations.stream().map(this::mapToStatusResponse).toList();
    }

    /**
     * Resend verification code
     */
    public TenantRegistrationResponse resendVerificationCode(String registrationId) {
        log.info("Resending verification code for registration: {}", registrationId);

        TenantRegistration registration = tenantRegistrationRepository
                .findByRegistrationId(registrationId)
                .orElseThrow(() -> new BusinessException("Registration not found: " + registrationId));

        if (registration.getStatus() != TenantRegistration.RegistrationStatus.PENDING_VERIFICATION) {
            throw new BusinessException("Cannot resend verification code. Current status: " + registration.getStatus());
        }

        if (registration.isExpired()) {
            throw new BusinessException("Registration has expired. Please register again.");
        }

        // Generate new verification code
        String newVerificationCode = generateVerificationCode();
        registration.setVerificationCode(newVerificationCode);
        registration.setVerificationAttempts(0);
        registration.setExpiresAt(LocalDateTime.now().plusHours(24));
        tenantRegistrationRepository.save(registration);

        // Send new verification email
        try {
            emailService.sendTenantRegistrationVerificationEmail(
                    registration.getAdminEmail(),
                    registration.getAdminFirstName(),
                    registrationId,
                    newVerificationCode,
                    registration.getTenantName(),
                    "en" // Default to English, can be enhanced to detect locale from request
            );
            loggingService.logBusinessEvent("VERIFICATION_CODE_RESENT", "TenantRegistration",
                    registrationId, "New verification code sent");
        } catch (Exception e) {
            log.error("Failed to send verification email for registration: {}", registrationId, e);
            throw new BusinessException("Failed to send verification email. Please try again later.");
        }

        return TenantRegistrationResponse.builder()
                .registrationId(registration.getRegistrationId())
                .tenantName(registration.getTenantName())
                .tenantDomain(registration.getTenantDomain())
                .adminEmail(registration.getAdminEmail())
                .status(registration.getStatus().name())
                .createdAt(registration.getCreatedAt())
                .expiresAt(registration.getExpiresAt())
                .message("New verification code sent to your email.")
                .build();
    }

    /**
     * Clean up expired registrations
     */
    public void cleanupExpiredRegistrations() {
        log.info("Cleaning up expired registrations");

        List<TenantRegistration> expiredRegistrations = tenantRegistrationRepository
                .findExpiredRegistrations(LocalDateTime.now());

        for (TenantRegistration registration : expiredRegistrations) {
            registration.setStatus(TenantRegistration.RegistrationStatus.EXPIRED);
            tenantRegistrationRepository.save(registration);
            loggingService.logBusinessEvent("REGISTRATION_EXPIRED", "TenantRegistration",
                    registration.getRegistrationId(), "Registration expired automatically");
        }

        log.info("Cleaned up {} expired registrations", expiredRegistrations.size());
    }

    // Helper methods
    private String generateRegistrationId() {
        return "REG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateVerificationCode() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }

    private TenantRegistrationStatusResponse mapToStatusResponse(TenantRegistration registration) {
        return TenantRegistrationStatusResponse.builder()
                .registrationId(registration.getRegistrationId())
                .tenantName(registration.getTenantName())
                .adminEmail(registration.getAdminEmail())
                .adminName(registration.getAdminFirstName() + " " + registration.getAdminLastName())
                .companyName(registration.getCompanyName())
                .status(registration.getStatus().name())
                .subscriptionPlan(registration.getSubscriptionPlan())
                .maxUsers(registration.getMaxUsers())
                .maxStorageGB(registration.getMaxStorageGB())
                .createdAt(registration.getCreatedAt())
                .verifiedAt(registration.getVerifiedAt())
                .approvedAt(registration.getApprovedAt())
                .expiresAt(registration.getExpiresAt())
                .adminNotes(registration.getAdminNotes())
                .rejectionReason(registration.getRejectionReason())
                .build();
    }
}
