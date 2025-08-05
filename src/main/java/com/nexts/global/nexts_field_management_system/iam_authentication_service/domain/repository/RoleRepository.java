package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.Role;

@Repository
public interface RoleRepository extends BaseRepository<Role, Long> {
    
    Optional<Role> findByTenantIdAndName(Long tenantId, String name);
    
    @Query("SELECT DISTINCT r FROM Role r " +
       "JOIN UserRole ur ON r.id = ur.id.roleId " +
       "WHERE ur.id.userId = :userId")
    List<Role> findRolesByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT r FROM Role r " +
          "JOIN UserRole ur ON r.id = ur.id.roleId " +
          "WHERE ur.id.userId = :userId AND ur.id.projectId = :projectId")
    List<Role> findRolesByUserIdAndProjectId(@Param("userId") Long userId, @Param("projectId") Long projectId);
} 