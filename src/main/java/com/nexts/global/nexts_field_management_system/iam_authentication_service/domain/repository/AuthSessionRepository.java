package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.AuthSession;

@Repository
public interface AuthSessionRepository extends BaseRepository<AuthSession, Long> {
    
    Optional<AuthSession> findByRefreshToken(String refreshToken);
    
    void deleteByRefreshToken(String refreshToken);
} 