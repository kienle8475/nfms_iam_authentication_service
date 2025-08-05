package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for tenant registration response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantRegistrationResponse {

    private String registrationId;
    private String tenantName;
    private String tenantDomain;
    private String adminEmail;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String message;
}
