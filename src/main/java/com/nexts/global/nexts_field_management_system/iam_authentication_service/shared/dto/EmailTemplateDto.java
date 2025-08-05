package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto;

import java.time.LocalDateTime;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.EmailTemplate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for email template operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailTemplateDto {

    private Long id;

    @NotBlank(message = "Template code is required")
    @Size(max = 100, message = "Template code must not exceed 100 characters")
    private String templateCode;

    @NotBlank(message = "Template name is required")
    @Size(max = 255, message = "Template name must not exceed 255 characters")
    private String templateName;

    @NotBlank(message = "Subject template is required")
    private String subjectTemplate;

    @NotBlank(message = "Body template is required")
    private String bodyTemplate;

    @NotBlank(message = "Locale is required")
    @Size(max = 10, message = "Locale must not exceed 10 characters")
    private String locale;

    @NotNull(message = "Active status is required")
    private Boolean isActive;

    @NotNull(message = "Template type is required")
    private EmailTemplate.TemplateType templateType;

    private String description;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    /**
     * Convert entity to DTO
     */
    public static EmailTemplateDto fromEntity(EmailTemplate entity) {
        return EmailTemplateDto.builder()
                .id(entity.getId())
                .templateCode(entity.getTemplateCode())
                .templateName(entity.getTemplateName())
                .subjectTemplate(entity.getSubjectTemplate())
                .bodyTemplate(entity.getBodyTemplate())
                .locale(entity.getLocale())
                .isActive(entity.getIsActive())
                .templateType(entity.getTemplateType())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .build();
    }

    /**
     * Convert DTO to entity
     */
    public EmailTemplate toEntity() {
        return EmailTemplate.builder()
                .id(this.id)
                .templateCode(this.templateCode)
                .templateName(this.templateName)
                .subjectTemplate(this.subjectTemplate)
                .bodyTemplate(this.bodyTemplate)
                .locale(this.locale)
                .isActive(this.isActive)
                .templateType(this.templateType)
                .description(this.description)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt)
                .createdBy(this.createdBy)
                .updatedBy(this.updatedBy)
                .build();
    }
}
