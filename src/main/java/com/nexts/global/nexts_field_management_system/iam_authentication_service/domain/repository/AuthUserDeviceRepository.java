package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.AuthUserDevice;

@Repository
public interface AuthUserDeviceRepository extends BaseRepository<AuthUserDevice, Long> {
    
    Optional<AuthUserDevice> findByUserId(Long userId);
    
    List<AuthUserDevice> findAllByUserId(Long userId);
} 