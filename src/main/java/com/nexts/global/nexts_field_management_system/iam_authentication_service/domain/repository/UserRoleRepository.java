package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.UserRole;

@Repository
public interface UserRoleRepository extends BaseRepository<UserRole, UserRole.UserRoleId> {
    
    @Query("SELECT ur FROM UserRole ur WHERE ur.id.userId = :userId AND ur.id.projectId = :projectId")
    List<UserRole> findByUserIdAndProjectId(@Param("userId") Long userId, @Param("projectId") Long projectId);
    
    @Query("SELECT ur FROM UserRole ur WHERE ur.id.userId = :userId AND ur.id.projectId IS NULL")
    List<UserRole> findGlobalRolesByUserId(@Param("userId") Long userId);
} 