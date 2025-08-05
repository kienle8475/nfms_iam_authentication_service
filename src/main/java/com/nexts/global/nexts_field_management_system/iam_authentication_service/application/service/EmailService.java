package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.EmailTemplate;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception.BusinessException;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Enhanced Email Service with i18n support and database-stored templates
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final MessageSource messageSource;
    private final EmailTemplateService emailTemplateService;

    @Value("${spring.mail.username:no-reply@example.com}")
    private String fromEmail;

    @Value("${app.email.default-locale:en}")
    private String defaultLocale;

    /**
     * Send tenant registration verification email with i18n support
     */
    public void sendTenantRegistrationVerificationEmail(String email, String firstName,
            String registrationId, String verificationCode, String tenantName, String locale) {

        log.info("Sending verification email to: {} for registration: {} with locale: {}",
                email, registrationId, locale);

        Map<String, Object> templateData = new HashMap<>();
        templateData.put("firstName", firstName);
        templateData.put("registrationId", registrationId);
        templateData.put("verificationCode", verificationCode);
        templateData.put("tenantName", tenantName);

        sendEmailWithTemplate("TENANT_REGISTRATION_VERIFICATION", email, templateData, locale);
    }

    /**
     * Send tenant registration approval email with i18n support
     */
    public void sendTenantRegistrationApprovalEmail(String email, String firstName,
            String tenantName, String tenantDomain, String locale) {

        log.info("Sending approval email to: {} for tenant: {} with locale: {}",
                email, tenantName, locale);

        Map<String, Object> templateData = new HashMap<>();
        templateData.put("firstName", firstName);
        templateData.put("tenantName", tenantName);
        templateData.put("tenantDomain", tenantDomain);

        sendEmailWithTemplate("TENANT_REGISTRATION_APPROVAL", email, templateData, locale);
    }

    /**
     * Send tenant registration rejection email with i18n support
     */
    public void sendTenantRegistrationRejectionEmail(String email, String firstName,
            String tenantName, String rejectionReason, String locale) {

        log.info("Sending rejection email to: {} for tenant: {} with locale: {}",
                email, tenantName, locale);

        Map<String, Object> templateData = new HashMap<>();
        templateData.put("firstName", firstName);
        templateData.put("tenantName", tenantName);
        templateData.put("rejectionReason", rejectionReason);

        sendEmailWithTemplate("TENANT_REGISTRATION_REJECTION", email, templateData, locale);
    }

    /**
     * Send password reset email with i18n support
     */
    public void sendPasswordResetEmail(String email, String firstName, String resetToken, String locale) {
        log.info("Sending password reset email to: {} with locale: {}", email, locale);

        Map<String, Object> templateData = new HashMap<>();
        templateData.put("firstName", firstName);
        templateData.put("resetToken", resetToken);

        sendEmailWithTemplate("PASSWORD_RESET", email, templateData, locale);
    }

    /**
     * Send welcome email with i18n support
     */
    public void sendWelcomeEmail(String email, String firstName, String tenantName, String locale) {
        log.info("Sending welcome email to: {} for tenant: {} with locale: {}",
                email, tenantName, locale);

        Map<String, Object> templateData = new HashMap<>();
        templateData.put("firstName", firstName);
        templateData.put("tenantName", tenantName);

        sendEmailWithTemplate("WELCOME_EMAIL", email, templateData, locale);
    }

    /**
     * Generic method to send email using database template with i18n support
     */
    public void sendEmailWithTemplate(String templateCode, String toEmail,
            Map<String, Object> templateData, String locale) {

        try {
            // Normalize locale
            String normalizedLocale = normalizeLocale(locale);

            // Get template from database
            Optional<EmailTemplate> templateOpt = emailTemplateService
                    .getTemplateWithFallback(templateCode, normalizedLocale);

            if (templateOpt.isEmpty()) {
                log.error("Template not found: {} for locale: {}", templateCode, normalizedLocale);
                throw new BusinessException("Email template not found: " + templateCode);
            }

            EmailTemplate template = templateOpt.get();

            // Process template with Thymeleaf
            String processedSubject = processTemplate(template.getSubjectTemplate(), templateData);
            String processedBody = processTemplate(template.getBodyTemplate(), templateData);

            // Send email based on template type
            if (template.getTemplateType() == EmailTemplate.TemplateType.HTML) {
                sendHtmlEmail(toEmail, processedSubject, processedBody);
            } else {
                sendTextEmail(toEmail, processedSubject, processedBody);
            }

            log.info("Email sent successfully to: {} using template: {} (locale: {})",
                    toEmail, templateCode, template.getLocale());

        } catch (BusinessException | MessagingException e) {
            log.error("Failed to send email to: {} using template: {}", toEmail, templateCode, e);
            throw new BusinessException("Failed to send email: " + e.getMessage());
        }
    }

    /**
     * Send HTML email
     */
    private void sendHtmlEmail(String toEmail, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(htmlContent, true); // true indicates HTML content

        mailSender.send(message);
        log.debug("HTML email sent to: {} with subject: {}", toEmail, subject);
    }

    /**
     * Send text email
     */
    private void sendTextEmail(String toEmail, String subject, String textContent) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(textContent);

        mailSender.send(message);
        log.debug("Text email sent to: {} with subject: {}", toEmail, subject);
    }

    /**
     * Process template with Thymeleaf
     */
    public String processTemplate(String templateContent, Map<String, Object> variables) {
        Context context = new Context();

        // Add all variables to context
        if (variables != null) {
            variables.forEach(context::setVariable);
        }

        // Add common variables
        context.setVariable("currentYear", java.time.Year.now().getValue());
        context.setVariable("currentDate", java.time.LocalDate.now());

        return templateEngine.process(templateContent, context);
    }

    /**
     * Normalize locale string
     */
    private String normalizeLocale(String locale) {
        if (locale == null || locale.trim().isEmpty()) {
            return defaultLocale;
        }

        // Convert to lowercase and ensure it's a valid locale
        String normalized = locale.toLowerCase().trim();

        // Handle common locale variations
        switch (normalized) {
            case "vi", "vi-vn", "vietnamese" -> {
                return "vi";
            }
            case "en", "en-us", "en-gb", "english" -> {
                return "en";
            }
            default -> {
                if (normalized.matches("^[a-z]{2}(-[A-Z]{2})?$")) {
                    return normalized;
                }
                return defaultLocale;
            }
        }
    }

    /**
     * Get localized message from message source
     */
    public String getLocalizedMessage(String messageKey, Object[] args, String locale) {
        try {
            Locale targetLocale = new Locale(normalizeLocale(locale));
            return messageSource.getMessage(messageKey, args, targetLocale);
        } catch (NoSuchMessageException e) {
            log.warn("Failed to get localized message for key: {} with locale: {}", messageKey, locale, e);
            // Fallback to default locale
            return messageSource.getMessage(messageKey, args, LocaleContextHolder.getLocale());
        }
    }

    /**
     * Get localized message with default locale
     */
    public String getLocalizedMessage(String messageKey, Object[] args) {
        return getLocalizedMessage(messageKey, args, defaultLocale);
    }

    /**
     * Get localized message without arguments
     */
    public String getLocalizedMessage(String messageKey, String locale) {
        return getLocalizedMessage(messageKey, null, locale);
    }

    /**
     * Test email sending functionality
     */
    public void sendTestEmail(String toEmail, String locale) {
        log.info("Sending test email to: {} with locale: {}", toEmail, locale);

        Map<String, Object> templateData = new HashMap<>();
        templateData.put("firstName", "Test User");
        templateData.put("tenantName", "Test Tenant");
        templateData.put("verificationCode", "123456");
        templateData.put("registrationId", "TEST-001");

        sendEmailWithTemplate("TENANT_REGISTRATION_VERIFICATION", toEmail, templateData, locale);
    }

    /**
     * Legacy methods for backward compatibility (without locale parameter)
     */
    public void sendTenantRegistrationVerificationEmail(String email, String firstName,
            String registrationId, String verificationCode) {
        sendTenantRegistrationVerificationEmail(email, firstName, registrationId, verificationCode, "Unknown Tenant", defaultLocale);
    }

    public void sendTenantRegistrationApprovalEmail(String email, String firstName,
            String tenantName, String tenantDomain) {
        sendTenantRegistrationApprovalEmail(email, firstName, tenantName, tenantDomain, defaultLocale);
    }

    public void sendTenantRegistrationRejectionEmail(String email, String firstName,
            String tenantName, String rejectionReason) {
        sendTenantRegistrationRejectionEmail(email, firstName, tenantName, rejectionReason, defaultLocale);
    }

    public void sendPasswordResetEmail(String email, String firstName, String resetToken) {
        sendPasswordResetEmail(email, firstName, resetToken, defaultLocale);
    }

    public void sendWelcomeEmail(String email, String firstName, String tenantName) {
        sendWelcomeEmail(email, firstName, tenantName, defaultLocale);
    }
}
