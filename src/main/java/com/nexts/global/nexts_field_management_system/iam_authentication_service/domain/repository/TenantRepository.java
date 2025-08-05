package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.Tenant;

@Repository
public interface TenantRepository extends BaseRepository<Tenant, Long> {
    
    Optional<Tenant> findByCode(String code);
    
    Optional<Tenant> findByCodeAndStatus(String code, String status);
} 