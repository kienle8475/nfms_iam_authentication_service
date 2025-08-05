package com.nexts.global.nexts_field_management_system.iam_authentication_service.interfaces.rest;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service.EmailService;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service.EmailTemplateService;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.EmailTemplate;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.ApiResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.EmailTemplateDto;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils.ResponseUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for managing email templates
 */
@RestController
@RequestMapping("/api/v1/email-templates")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Email Templates", description = "Email template management APIs")
public class EmailTemplateController {

    private final EmailTemplateService emailTemplateService;
    private final EmailService emailService;

    /**
     * Get all active email templates
     */
    @GetMapping
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Get all active email templates", description = "Retrieve all active email templates")
    public ResponseEntity<ApiResponse<List<EmailTemplateDto>>> getAllTemplates(HttpServletRequest request) {
        log.info("Getting all active email templates");
        List<EmailTemplateDto> templates = emailTemplateService.getAllActiveTemplates();
        return ResponseUtils.success(templates, "Email templates retrieved successfully", request);
    }

    /**
     * Get email template by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Get email template by ID", description = "Retrieve a specific email template by its ID")
    public ResponseEntity<ApiResponse<EmailTemplateDto>> getTemplateById(
            @Parameter(description = "Template ID") @PathVariable Long id, HttpServletRequest request) {
        log.info("Getting email template by ID: {}", id);
        EmailTemplateDto template = emailTemplateService.getTemplateById(id);
        return ResponseUtils.success(template, "Email template retrieved successfully", request);
    }

    /**
     * Get templates by locale
     */
    @GetMapping("/locale/{locale}")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Get templates by locale", description = "Retrieve all templates for a specific locale")
    public ResponseEntity<ApiResponse<List<EmailTemplateDto>>> getTemplatesByLocale(
            @Parameter(description = "Locale code (e.g., en, vi)") @PathVariable String locale, HttpServletRequest request) {
        log.info("Getting email templates for locale: {}", locale);
        List<EmailTemplateDto> templates = emailTemplateService.getTemplatesByLocale(locale);
        return ResponseUtils.success(templates, "Email templates retrieved successfully", request);
    }

    /**
     * Get templates by type
     */
    @GetMapping("/type/{templateType}")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Get templates by type", description = "Retrieve all templates of a specific type")
    public ResponseEntity<ApiResponse<List<EmailTemplateDto>>> getTemplatesByType(
            @Parameter(description = "Template type (HTML, TEXT, MARKDOWN)")
            @PathVariable EmailTemplate.TemplateType templateType, HttpServletRequest request) {
        log.info("Getting email templates by type: {}", templateType);
        List<EmailTemplateDto> templates = emailTemplateService.getTemplatesByType(templateType);
        return ResponseUtils.success(templates, "Email templates retrieved successfully", request);
    }

    /**
     * Search templates by code pattern
     */
    @GetMapping("/search/code")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Search templates by code", description = "Search templates by code pattern")
    public ResponseEntity<ApiResponse<List<EmailTemplateDto>>> searchTemplatesByCode(
            @Parameter(description = "Code pattern to search for") @RequestParam String pattern, HttpServletRequest request) {
        log.info("Searching email templates by code pattern: {}", pattern);
        List<EmailTemplateDto> templates = emailTemplateService.searchTemplatesByCode(pattern);
        return ResponseUtils.success(templates, "Email templates search completed", request);
    }

    /**
     * Search templates by name pattern
     */
    @GetMapping("/search/name")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Search templates by name", description = "Search templates by name pattern")
    public ResponseEntity<ApiResponse<List<EmailTemplateDto>>> searchTemplatesByName(
            @Parameter(description = "Name pattern to search for") @RequestParam String pattern, HttpServletRequest request) {
        log.info("Searching email templates by name pattern: {}", pattern);
        List<EmailTemplateDto> templates = emailTemplateService.searchTemplatesByName(pattern);
        return ResponseUtils.success(templates, "Email templates search completed", request);
    }

    /**
     * Get all templates for a specific code (all locales)
     */
    @GetMapping("/code/{templateCode}")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Get templates by code", description = "Retrieve all templates for a specific code across all locales")
    public ResponseEntity<ApiResponse<List<EmailTemplateDto>>> getTemplatesByCode(
            @Parameter(description = "Template code") @PathVariable String templateCode, HttpServletRequest request) {
        log.info("Getting all templates for code: {}", templateCode);
        List<EmailTemplateDto> templates = emailTemplateService.getAllTemplatesByCode(templateCode);
        return ResponseUtils.success(templates, "Email templates retrieved successfully", request);
    }

    /**
     * Create new email template
     */
    @PostMapping
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Create email template", description = "Create a new email template")
    public ResponseEntity<ApiResponse<EmailTemplateDto>> createTemplate(
            @Parameter(description = "Email template data") @Valid @RequestBody EmailTemplateDto templateDto, HttpServletRequest request) {
        log.info("Creating new email template: {}", templateDto.getTemplateCode());
        EmailTemplate createdTemplate = emailTemplateService.createTemplate(templateDto);
        EmailTemplateDto responseDto = EmailTemplateDto.fromEntity(createdTemplate);
        return ResponseUtils.created(responseDto, "Email template created successfully", request);
    }

    /**
     * Update existing email template
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Update email template", description = "Update an existing email template")
    public ResponseEntity<ApiResponse<EmailTemplateDto>> updateTemplate(
            @Parameter(description = "Template ID") @PathVariable Long id,
            @Parameter(description = "Updated template data") @Valid @RequestBody EmailTemplateDto templateDto, HttpServletRequest request) {
        log.info("Updating email template with ID: {}", id);
        EmailTemplate updatedTemplate = emailTemplateService.updateTemplate(id, templateDto);
        EmailTemplateDto responseDto = EmailTemplateDto.fromEntity(updatedTemplate);
        return ResponseUtils.success(responseDto, "Email template updated successfully", request);
    }

    /**
     * Delete email template (soft delete)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Delete email template", description = "Soft delete an email template")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @Parameter(description = "Template ID") @PathVariable Long id, HttpServletRequest request) {
        log.info("Deleting email template with ID: {}", id);
        emailTemplateService.deleteTemplate(id);
        return ResponseUtils.success(null, "Email template deleted successfully", request);
    }

    /**
     * Toggle template status (activate/deactivate)
     */
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Toggle template status", description = "Activate or deactivate an email template")
    public ResponseEntity<ApiResponse<EmailTemplateDto>> toggleTemplateStatus(
            @Parameter(description = "Template ID") @PathVariable Long id, HttpServletRequest request) {
        log.info("Toggling status for email template with ID: {}", id);
        EmailTemplate updatedTemplate = emailTemplateService.toggleTemplateStatus(id);
        EmailTemplateDto responseDto = EmailTemplateDto.fromEntity(updatedTemplate);
        return ResponseUtils.success(responseDto, "Email template status updated successfully", request);
    }

    /**
     * Get template statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Get template statistics", description = "Get statistics about email templates")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTemplateStatistics(HttpServletRequest request) {
        log.info("Getting email template statistics");
        Map<String, Object> statistics = emailTemplateService.getTemplateStatistics();
        return ResponseUtils.success(statistics, "Template statistics retrieved successfully", request);
    }

    /**
     * Test email template
     */
    @PostMapping("/test")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Test email template", description = "Send a test email using a specific template")
    public ResponseEntity<ApiResponse<Void>> testEmailTemplate(
            @Parameter(description = "Email address to send test to") @RequestParam String email,
            @Parameter(description = "Template code to test") @RequestParam String templateCode,
            @Parameter(description = "Locale for the template") @RequestParam(defaultValue = "en") String locale, HttpServletRequest request) {
        log.info("Testing email template: {} for email: {} with locale: {}", templateCode, email, locale);

        // Create test data
        Map<String, Object> testData = Map.of(
                "firstName", "Test User",
                "tenantName", "Test Tenant",
                "verificationCode", "123456",
                "registrationId", "TEST-001",
                "tenantDomain", "test.example.com",
                "rejectionReason", "Test rejection reason",
                "resetToken", "test-reset-token"
        );

        emailService.sendEmailWithTemplate(templateCode, email, testData, locale);
        return ResponseUtils.success(null, "Test email sent successfully", request);
    }

    /**
     * Preview email template
     */
    @PostMapping("/preview")
    @PreAuthorize("hasRole('ROOT')")
    @Operation(summary = "Preview email template", description = "Preview how an email template will look with given data")
    public ResponseEntity<ApiResponse<Map<String, String>>> previewEmailTemplate(
            @Parameter(description = "Template code") @RequestParam String templateCode,
            @Parameter(description = "Locale for the template") @RequestParam(defaultValue = "en") String locale,
            @Parameter(description = "Template data") @RequestBody(required = false) Map<String, Object> templateData, HttpServletRequest request) {
        log.info("Previewing email template: {} with locale: {}", templateCode, locale);

        // Get template
        var templateOpt = emailTemplateService.getTemplateWithFallback(templateCode, locale);
        if (templateOpt.isEmpty()) {
            return ResponseUtils.error("Template not found: " + templateCode, List.of(), org.springframework.http.HttpStatus.NOT_FOUND, request);
        }

        EmailTemplate template = templateOpt.get();

        // Process template with test data if none provided
        Map<String, Object> data = templateData != null ? templateData : Map.of(
                "firstName", "Preview User",
                "tenantName", "Preview Tenant",
                "verificationCode", "123456",
                "registrationId", "PREVIEW-001",
                "tenantDomain", "preview.example.com",
                "rejectionReason", "Preview rejection reason",
                "resetToken", "preview-reset-token"
        );

        // Process template
        String processedSubject = emailService.processTemplate(template.getSubjectTemplate(), data);
        String processedBody = emailService.processTemplate(template.getBodyTemplate(), data);

        Map<String, String> preview = Map.of(
                "subject", processedSubject,
                "body", processedBody,
                "templateType", template.getTemplateType().name(),
                "locale", template.getLocale()
        );

        return ResponseUtils.success(preview, "Email template preview generated successfully", request);
    }
}
