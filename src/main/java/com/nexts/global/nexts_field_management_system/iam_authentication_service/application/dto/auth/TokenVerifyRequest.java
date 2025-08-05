package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenVerifyRequest {
    
    @NotBlank(message = "Token is required")
    private String token;
    
    private String tenantCode;
    private String projectCode;
} 