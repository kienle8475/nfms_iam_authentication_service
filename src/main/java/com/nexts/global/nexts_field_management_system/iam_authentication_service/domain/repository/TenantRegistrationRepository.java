package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.TenantRegistration;

/**
 * Repository for tenant registration operations
 */
@Repository
public interface TenantRegistrationRepository extends JpaRepository<TenantRegistration, Long> {

    /**
     * Find by registration ID
     */
    Optional<TenantRegistration> findByRegistrationId(String registrationId);

    /**
     * Find by admin email
     */
    List<TenantRegistration> findByAdminEmail(String adminEmail);

    /**
     * Find by tenant domain
     */
    Optional<TenantRegistration> findByTenantDomain(String tenantDomain);

    /**
     * Find by status
     */
    List<TenantRegistration> findByStatus(TenantRegistration.RegistrationStatus status);

    /**
     * Find by status with pagination
     */
    Page<TenantRegistration> findByStatus(TenantRegistration.RegistrationStatus status, Pageable pageable);

    /**
     * Find expired registrations
     */
    @Query("SELECT tr FROM TenantRegistration tr WHERE tr.expiresAt < :now AND tr.status = 'PENDING_VERIFICATION'")
    List<TenantRegistration> findExpiredRegistrations(@Param("now") LocalDateTime now);

    /**
     * Find registrations that need admin review (verified but not
     * approved/rejected)
     */
    @Query("SELECT tr FROM TenantRegistration tr WHERE tr.status = 'VERIFIED' ORDER BY tr.verifiedAt ASC")
    List<TenantRegistration> findRegistrationsNeedingReview();

    /**
     * Find by company name containing (case insensitive)
     */
    @Query("SELECT tr FROM TenantRegistration tr WHERE LOWER(tr.companyName) LIKE LOWER(CONCAT('%', :companyName, '%'))")
    List<TenantRegistration> findByCompanyNameContainingIgnoreCase(@Param("companyName") String companyName);

    /**
     * Find by admin name containing (case insensitive)
     */
    @Query("SELECT tr FROM TenantRegistration tr WHERE LOWER(tr.adminFirstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(tr.adminLastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<TenantRegistration> findByAdminNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Count by status
     */
    long countByStatus(TenantRegistration.RegistrationStatus status);

    /**
     * Find registrations created in date range
     */
    @Query("SELECT tr FROM TenantRegistration tr WHERE tr.createdAt BETWEEN :startDate AND :endDate")
    List<TenantRegistration> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find registrations that will expire soon (within next hour)
     */
    @Query("SELECT tr FROM TenantRegistration tr WHERE tr.expiresAt BETWEEN :now AND :oneHourLater AND tr.status = 'PENDING_VERIFICATION'")
    List<TenantRegistration> findRegistrationsExpiringSoon(@Param("now") LocalDateTime now,
            @Param("oneHourLater") LocalDateTime oneHourLater);

    /**
     * Check if tenant domain exists
     */
    boolean existsByTenantDomain(String tenantDomain);

    /**
     * Check if admin email exists in any registration
     */
    boolean existsByAdminEmail(String adminEmail);
}
