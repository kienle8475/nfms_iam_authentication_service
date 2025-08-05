package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.AuthLoginAttempt;

@Repository
public interface AuthLoginAttemptRepository extends BaseRepository<AuthLoginAttempt, Long> {
    
    List<AuthLoginAttempt> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<AuthLoginAttempt> findByEmailOrderByCreatedAtDesc(String email);
} 