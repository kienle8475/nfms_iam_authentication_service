package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.EmailTemplate;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.EmailTemplateRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.EmailTemplateDto;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for managing email templates
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmailTemplateService {

    private final EmailTemplateRepository emailTemplateRepository;

    /**
     * Get template by code and locale with fallback
     */
    public Optional<EmailTemplate> getTemplate(String templateCode, String locale) {
        log.debug("Getting template: {} for locale: {}", templateCode, locale);

        // Try to find exact match first
        Optional<EmailTemplate> exactMatch = emailTemplateRepository
                .findByTemplateCodeAndLocaleAndIsActiveTrue(templateCode, locale);

        if (exactMatch.isPresent()) {
            log.debug("Found exact match for template: {} locale: {}", templateCode, locale);
            return exactMatch;
        }

        // Fallback to English if not found
        if (!"en".equals(locale)) {
            log.debug("No exact match found, falling back to English for template: {}", templateCode);
            return emailTemplateRepository
                    .findByTemplateCodeAndLocaleAndIsActiveTrue(templateCode, "en");
        }

        log.warn("Template not found: {} for locale: {}", templateCode, locale);
        return Optional.empty();
    }

    /**
     * Get template with locale fallback using repository query
     */
    public Optional<EmailTemplate> getTemplateWithFallback(String templateCode, String locale) {
        log.debug("Getting template with fallback: {} for locale: {}", templateCode, locale);
        return emailTemplateRepository.findByTemplateCodeWithLocaleFallback(templateCode, locale);
    }

    /**
     * Create new email template
     */
    public EmailTemplate createTemplate(EmailTemplateDto templateDto) {
        log.info("Creating new email template: {}", templateDto.getTemplateCode());

        // Check if template already exists
        if (emailTemplateRepository.existsByTemplateCode(templateDto.getTemplateCode())) {
            throw new BusinessException("Template with code " + templateDto.getTemplateCode() + " already exists");
        }

        EmailTemplate template = templateDto.toEntity();
        EmailTemplate savedTemplate = emailTemplateRepository.save(template);

        log.info("Created email template: {} with ID: {}", savedTemplate.getTemplateCode(), savedTemplate.getId());
        return savedTemplate;
    }

    /**
     * Update existing email template
     */
    public EmailTemplate updateTemplate(Long id, EmailTemplateDto templateDto) {
        log.info("Updating email template with ID: {}", id);

        EmailTemplate existingTemplate = emailTemplateRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Template not found with ID: " + id));

        // Update fields
        existingTemplate.setTemplateName(templateDto.getTemplateName());
        existingTemplate.setSubjectTemplate(templateDto.getSubjectTemplate());
        existingTemplate.setBodyTemplate(templateDto.getBodyTemplate());
        existingTemplate.setIsActive(templateDto.getIsActive());
        existingTemplate.setTemplateType(templateDto.getTemplateType());
        existingTemplate.setDescription(templateDto.getDescription());
        existingTemplate.setUpdatedBy(templateDto.getUpdatedBy());

        EmailTemplate updatedTemplate = emailTemplateRepository.save(existingTemplate);

        log.info("Updated email template: {} with ID: {}", updatedTemplate.getTemplateCode(), updatedTemplate.getId());
        return updatedTemplate;
    }

    /**
     * Delete email template (soft delete by setting isActive to false)
     */
    public void deleteTemplate(Long id) {
        log.info("Deleting email template with ID: {}", id);

        EmailTemplate template = emailTemplateRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Template not found with ID: " + id));

        template.setIsActive(false);
        emailTemplateRepository.save(template);

        log.info("Deleted email template: {} with ID: {}", template.getTemplateCode(), template.getId());
    }

    /**
     * Get all active templates
     */
    public List<EmailTemplateDto> getAllActiveTemplates() {
        log.debug("Getting all active email templates");

        return emailTemplateRepository.findByIsActiveTrue()
                .stream()
                .map(EmailTemplateDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get templates by locale
     */
    public List<EmailTemplateDto> getTemplatesByLocale(String locale) {
        log.debug("Getting email templates for locale: {}", locale);

        return emailTemplateRepository.findByLocaleAndIsActiveTrue(locale)
                .stream()
                .map(EmailTemplateDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get templates by type
     */
    public List<EmailTemplateDto> getTemplatesByType(EmailTemplate.TemplateType templateType) {
        log.debug("Getting email templates by type: {}", templateType);

        return emailTemplateRepository.findByTemplateTypeAndIsActiveTrue(templateType)
                .stream()
                .map(EmailTemplateDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Search templates by code pattern
     */
    public List<EmailTemplateDto> searchTemplatesByCode(String pattern) {
        log.debug("Searching email templates by code pattern: {}", pattern);

        return emailTemplateRepository.findByTemplateCodePattern(pattern)
                .stream()
                .map(EmailTemplateDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Search templates by name pattern
     */
    public List<EmailTemplateDto> searchTemplatesByName(String pattern) {
        log.debug("Searching email templates by name pattern: {}", pattern);

        return emailTemplateRepository.findByTemplateNamePattern(pattern)
                .stream()
                .map(EmailTemplateDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get template by ID
     */
    public EmailTemplateDto getTemplateById(Long id) {
        log.debug("Getting email template by ID: {}", id);

        EmailTemplate template = emailTemplateRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Template not found with ID: " + id));

        return EmailTemplateDto.fromEntity(template);
    }

    /**
     * Get all templates for a specific code (all locales)
     */
    public List<EmailTemplateDto> getAllTemplatesByCode(String templateCode) {
        log.debug("Getting all templates for code: {}", templateCode);

        return emailTemplateRepository.findByTemplateCodeAndIsActiveTrue(templateCode)
                .stream()
                .map(EmailTemplateDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Activate/Deactivate template
     */
    public EmailTemplate toggleTemplateStatus(Long id) {
        log.info("Toggling status for email template with ID: {}", id);

        EmailTemplate template = emailTemplateRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Template not found with ID: " + id));

        template.setIsActive(!template.getIsActive());
        EmailTemplate updatedTemplate = emailTemplateRepository.save(template);

        log.info("Toggled status for email template: {} (ID: {}) to: {}",
                updatedTemplate.getTemplateCode(), updatedTemplate.getId(), updatedTemplate.getIsActive());

        return updatedTemplate;
    }

    /**
     * Get template statistics
     */
    public Map<String, Object> getTemplateStatistics() {
        log.debug("Getting email template statistics");

        List<EmailTemplate> allTemplates = emailTemplateRepository.findByIsActiveTrue();

        Map<String, Long> templatesByLocale = allTemplates.stream()
                .collect(Collectors.groupingBy(EmailTemplate::getLocale, Collectors.counting()));

        Map<String, Long> templatesByType = allTemplates.stream()
                .collect(Collectors.groupingBy(t -> t.getTemplateType().name(), Collectors.counting()));

        return Map.of(
                "totalTemplates", (long) allTemplates.size(),
                "templatesByLocale", templatesByLocale,
                "templatesByType", templatesByType
        );
    }
}
