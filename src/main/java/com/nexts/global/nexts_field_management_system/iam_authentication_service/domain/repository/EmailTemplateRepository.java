package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.EmailTemplate;

/**
 * Repository for email template operations
 */
@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {

    /**
     * Find template by code and locale
     */
    Optional<EmailTemplate> findByTemplateCodeAndLocaleAndIsActiveTrue(String templateCode, String locale);

    /**
     * Find all templates by code (all locales)
     */
    List<EmailTemplate> findByTemplateCodeAndIsActiveTrue(String templateCode);

    /**
     * Find template by code with locale fallback (exact match first, then
     * English fallback)
     */
    @Query("""
        SELECT et FROM EmailTemplate et 
        WHERE et.templateCode = :templateCode 
        AND et.isActive = true 
        AND (et.locale = :locale OR et.locale = 'en')
        ORDER BY 
            CASE WHEN et.locale = :locale THEN 0 ELSE 1 END,
            et.locale
        LIMIT 1
        """)
    Optional<EmailTemplate> findByTemplateCodeWithLocaleFallback(
            @Param("templateCode") String templateCode,
            @Param("locale") String locale);

    /**
     * Find all active templates
     */
    List<EmailTemplate> findByIsActiveTrue();

    /**
     * Find templates by locale
     */
    List<EmailTemplate> findByLocaleAndIsActiveTrue(String locale);

    /**
     * Find templates by type
     */
    List<EmailTemplate> findByTemplateTypeAndIsActiveTrue(EmailTemplate.TemplateType templateType);

    /**
     * Check if template exists by code
     */
    boolean existsByTemplateCode(String templateCode);

    /**
     * Find templates by code pattern (for search functionality)
     */
    @Query("SELECT et FROM EmailTemplate et WHERE et.templateCode LIKE %:pattern% AND et.isActive = true")
    List<EmailTemplate> findByTemplateCodePattern(@Param("pattern") String pattern);

    /**
     * Find templates by name pattern (for search functionality)
     */
    @Query("SELECT et FROM EmailTemplate et WHERE et.templateName LIKE %:pattern% AND et.isActive = true")
    List<EmailTemplate> findByTemplateNamePattern(@Param("pattern") String pattern);
}
