package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.Permission;

@Repository
public interface PermissionRepository extends BaseRepository<Permission, Long> {
    
    @Query("SELECT DISTINCT p FROM Permission p " +
       "JOIN RolePermission rp ON p.id = rp.id.permissionId " +
       "JOIN UserRole ur ON rp.id.roleId = ur.id.roleId " +
       "WHERE ur.id.userId = :userId")
    List<Permission> findPermissionsByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT p FROM Permission p " +
          "JOIN RolePermission rp ON p.id = rp.id.permissionId " +
          "JOIN UserRole ur ON rp.id.roleId = ur.id.roleId " +
          "WHERE ur.id.userId = :userId AND ur.id.projectId = :projectId")
    List<Permission> findPermissionsByUserIdAndProjectId(@Param("userId") Long userId, @Param("projectId") Long projectId);
} 