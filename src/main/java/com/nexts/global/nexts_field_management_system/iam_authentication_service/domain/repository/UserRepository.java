package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.User;

@Repository
public interface UserRepository extends BaseRepository<User, Long> {
    
    Optional<User> findByTenantIdAndEmail(Long tenantId, String email);
    
    boolean existsByTenantIdAndEmail(Long tenantId, String email);
    
    @Query("SELECT u FROM User u WHERE u.tenant.id = :tenantId AND u.email = :email AND u.isActive = true")
    Optional<User> findActiveUserByTenantIdAndEmail(@Param("tenantId") Long tenantId, @Param("email") String email);
} 