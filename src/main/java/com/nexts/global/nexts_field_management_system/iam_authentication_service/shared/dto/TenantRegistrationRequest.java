package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for tenant registration request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantRegistrationRequest {

    // Tenant Information
    @NotBlank(message = "Tenant name is required")
    @Size(min = 2, max = 100, message = "Tenant name must be between 2 and 100 characters")
    private String tenantName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    // Admin User Information
    @NotBlank(message = "Admin first name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String adminFirstName;

    @NotBlank(message = "Admin last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String adminLastName;

    @NotBlank(message = "Admin email is required")
    @Email(message = "Invalid email format")
    private String adminEmail;

    @NotBlank(message = "Admin phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number format")
    private String adminPhone;

    // Business Information
    @NotBlank(message = "Company name is required")
    @Size(min = 2, max = 100, message = "Company name must be between 2 and 100 characters")
    private String companyName;

    @Size(max = 200, message = "Address must not exceed 200 characters")
    private String companyAddress;

    @Size(max = 50, message = "City must not exceed 50 characters")
    private String companyCity;

    @Size(max = 50, message = "State must not exceed 50 characters")
    private String companyState;

    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    private String companyPostalCode;

    @Size(max = 50, message = "Country must not exceed 50 characters")
    private String companyCountry;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String companyPhone;

    @Size(max = 100, message = "Website must not exceed 100 characters")
    private String companyWebsite;

    // Subscription Information
    @Builder.Default
    private String subscriptionPlan = "FREE";

    @Builder.Default
    private Integer maxUsers = 5;

    @Builder.Default
    private Integer maxStorageGB = 5;
}
