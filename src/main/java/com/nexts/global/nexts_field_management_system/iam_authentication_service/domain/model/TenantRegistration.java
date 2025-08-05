package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity for tenant registration
 */
@Entity
@Table(name = "tenant_registrations", schema = "iam")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_id", unique = true, nullable = false)
    private String registrationId;

    // Tenant Information
    @Column(name = "tenant_name", nullable = false)
    private String tenantName;

    @Column(name = "tenant_domain", nullable = false, unique = true)
    private String tenantDomain;

    @Column(name = "description")
    private String description;

    // Admin User Information
    @Column(name = "admin_first_name", nullable = false)
    private String adminFirstName;

    @Column(name = "admin_last_name", nullable = false)
    private String adminLastName;

    @Column(name = "admin_email", nullable = false)
    private String adminEmail;

    @Column(name = "admin_phone", nullable = false)
    private String adminPhone;

    // Business Information
    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "company_address")
    private String companyAddress;

    @Column(name = "company_city")
    private String companyCity;

    @Column(name = "company_state")
    private String companyState;

    @Column(name = "company_postal_code")
    private String companyPostalCode;

    @Column(name = "company_country")
    private String companyCountry;

    @Column(name = "company_phone")
    private String companyPhone;

    @Column(name = "company_website")
    private String companyWebsite;

    // Subscription Information
    @Column(name = "subscription_plan", nullable = false)
    private String subscriptionPlan;

    @Column(name = "max_users", nullable = false)
    private Integer maxUsers;

    @Column(name = "max_storage_gb", nullable = false)
    private Integer maxStorageGB;

    // Verification Information
    @Column(name = "verification_code", nullable = false)
    private String verificationCode;

    @Column(name = "verification_attempts", nullable = false)
    @Builder.Default
    private Integer verificationAttempts = 0;

    @Column(name = "max_verification_attempts", nullable = false)
    @Builder.Default
    private Integer maxVerificationAttempts = 5;

    // Status Information
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RegistrationStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "admin_notes")
    private String adminNotes;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "rejected_by")
    private String rejectedBy;

    // Tenant and User IDs after approval
    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "admin_user_id")
    private Long adminUserId;

    public enum RegistrationStatus {
        PENDING_VERIFICATION,
        VERIFIED,
        APPROVED,
        REJECTED,
        EXPIRED
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = RegistrationStatus.PENDING_VERIFICATION;
        }
        if (expiresAt == null) {
            expiresAt = createdAt.plusHours(24); // 24 hours expiration
        }
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean canVerify() {
        return status == RegistrationStatus.PENDING_VERIFICATION
                && !isExpired()
                && verificationAttempts < maxVerificationAttempts;
    }

    public boolean isVerified() {
        return status == RegistrationStatus.VERIFIED || status == RegistrationStatus.APPROVED;
    }

    public boolean isApproved() {
        return status == RegistrationStatus.APPROVED;
    }

    public boolean isRejected() {
        return status == RegistrationStatus.REJECTED;
    }
}
