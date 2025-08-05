package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for tenant registration status response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantRegistrationStatusResponse {

    private String registrationId;
    private String tenantName;
    private String adminEmail;
    private String adminName;
    private String companyName;
    private String status;
    private String subscriptionPlan;
    private Integer maxUsers;
    private Integer maxStorageGB;
    private LocalDateTime createdAt;
    private LocalDateTime verifiedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime expiresAt;
    private String adminNotes;
    private String rejectionReason;
}
