package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.AuthRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.AuthResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.RefreshTokenRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.RegisterRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.TokenVerifyRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.AuthLoginAttempt;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.AuthSession;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.AuthUserDevice;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.Permission;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.Role;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.Tenant;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.User;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model.UserRole;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.AuthLoginAttemptRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.AuthSessionRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.AuthUserDeviceRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.PermissionRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.RoleRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.TenantRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.UserRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.repository.UserRoleRepository;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception.AuthenticationException;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final AuthSessionRepository authSessionRepository;
    private final AuthLoginAttemptRepository authLoginAttemptRepository;
    private final AuthUserDeviceRepository authUserDeviceRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Processing registration for email: {}", request.getEmail());

        // Validate tenant
        Tenant tenant = validateAndGetTenant(request.getTenantCode());

        // Check if user already exists
        if (userRepository.existsByTenantIdAndEmail(tenant.getId(), request.getEmail())) {
            throw new BusinessException("User with this email already exists in this tenant");
        }

        // Create user
        User user = User.builder()
                .tenant(tenant)
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .isSuperAdmin(false)
                .isActive(true)
                .status("active")
                .createdAt(LocalDateTime.now())
                .build();

        user = userRepository.save(user);

        // Assign default role (user role)
        assignDefaultRole(user, tenant);

        // Create auth session
        String refreshToken = UUID.randomUUID().toString();
        AuthSession session = AuthSession.builder()
                .user(user)
                .refreshToken(refreshToken)
                .expiresAt(LocalDateTime.now().plusDays(1))
                .createdAt(LocalDateTime.now())
                .build();

        authSessionRepository.save(session);

        // Record device info
        if (request.getDeviceInfo() != null || request.getIpAddress() != null) {
            AuthUserDevice device = AuthUserDevice.builder()
                    .user(user)
                    .deviceInfo(request.getDeviceInfo())
                    .ipAddress(request.getIpAddress())
                    .lastActive(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .build();
            authUserDeviceRepository.save(device);
        }

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user.getEmail(), user.getId(), tenant.getId(), tenant.getCode());

        return buildAuthResponse(accessToken, refreshToken, user, tenant);
    }

    @Transactional
    public AuthResponse login(AuthRequest request) {
        log.info("Processing login for email: {}", request.getEmail());

        // Validate tenant
        Tenant tenant = validateAndGetTenant(request.getTenantCode());

        // Find user
        User user = userRepository.findByTenantIdAndEmail(tenant.getId(), request.getEmail())
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        // Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            recordFailedLoginAttempt(user, request.getIpAddress(), request.getDeviceInfo(), "Invalid password");
            throw new AuthenticationException("Invalid email or password");
        }

        // Check if user is active
        if (!user.getIsActive()) {
            recordFailedLoginAttempt(user, request.getIpAddress(), request.getDeviceInfo(), "User account is inactive");
            throw new AuthenticationException("User account is inactive");
        }

        userRepository.save(user);

        // Create or update auth session
        String refreshToken = UUID.randomUUID().toString();
        AuthSession session = AuthSession.builder()
                .user(user)
                .refreshToken(refreshToken)
                .expiresAt(LocalDateTime.now().plusDays(1))
                .createdAt(LocalDateTime.now())
                .build();

        authSessionRepository.save(session);

        // Update device info
        updateDeviceInfo(user.getId(), request.getDeviceInfo(), request.getIpAddress());

        // Record successful login
        recordSuccessfulLoginAttempt(user, request.getIpAddress(), request.getDeviceInfo());

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user.getEmail(), user.getId(), tenant.getId(), tenant.getCode());

        return buildAuthResponse(accessToken, refreshToken, user, tenant);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        log.info("Processing token refresh");

        // Validate tenant
        Tenant tenant = validateAndGetTenant(request.getTenantCode());

        // Find session by refresh token
        AuthSession session = authSessionRepository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new AuthenticationException("Invalid refresh token"));

        // Check if session is expired
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            authSessionRepository.delete(session);
            throw new AuthenticationException("Refresh token has expired");
        }

        // Find user
        User user = userRepository.findById(session.getUser().getId())
                .orElseThrow(() -> new AuthenticationException("User not found"));

        // Check if user belongs to tenant
        if (!user.getTenant().getId().equals(tenant.getId())) {
            throw new AuthenticationException("User does not belong to this tenant");
        }

        // Check if user is active
        if (!user.getIsActive()) {
            throw new AuthenticationException("User account is inactive");
        }

        // Generate new tokens
        String newAccessToken = jwtService.generateAccessToken(user.getEmail(), user.getId(), tenant.getId(), tenant.getCode());
        String newRefreshToken = UUID.randomUUID().toString();

        // Update session
        session.setRefreshToken(newRefreshToken);
        session.setExpiresAt(LocalDateTime.now().plusDays(1));
        authSessionRepository.save(session);

        return buildAuthResponse(newAccessToken, newRefreshToken, user, tenant);
    }

    @Transactional
    public AuthResponse verifyToken(TokenVerifyRequest request) {
        log.info("Verifying token");

        // Validate token
        if (!jwtService.validateToken(request.getToken())) {
            throw new AuthenticationException("Invalid or expired token");
        }

        // Extract user info from token
        // String email = jwtService.extractEmail(request.getToken());
        Long userId = jwtService.extractUserId(request.getToken());
        Long tenantId = jwtService.extractTenantId(request.getToken());
        String tenantCode = jwtService.extractTenantCode(request.getToken());

        // Validate tenant
        if (request.getTenantCode() != null && !request.getTenantCode().equals(tenantCode)) {
            throw new AuthenticationException("Token does not belong to this tenant");
        }

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthenticationException("User not found"));

        // Check if user is active
        if (!user.getIsActive()) {
            throw new AuthenticationException("User account is inactive");
        }

        // Find tenant
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new AuthenticationException("Tenant not found"));

        // Generate new access token
        String newAccessToken = jwtService.generateAccessToken(user.getEmail(), user.getId(), tenant.getId(), tenant.getCode());

        return buildAuthResponse(newAccessToken, null, user, tenant);
    }

    @Transactional
    public void logout(String refreshToken) {
        log.info("Processing logout");

        authSessionRepository.findByRefreshToken(refreshToken)
                .ifPresent(authSessionRepository::delete);
    }

    private Tenant validateAndGetTenant(String tenantCode) {
        if (tenantCode == null) {
            // Use default tenant for now
            return tenantRepository.findById(1L)
                    .orElseThrow(() -> new BusinessException("Default tenant not found"));
        }

        return tenantRepository.findByCode(tenantCode)
                .orElseThrow(() -> new BusinessException("Tenant not found: " + tenantCode));
    }

    private void assignDefaultRole(User user, Tenant tenant) {
        // Find default user role
        Optional<Role> defaultRole = roleRepository.findByTenantIdAndName(tenant.getId(), "user");

        if (defaultRole.isPresent()) {
            UserRole userRole = UserRole.builder()
                    .id(new UserRole.UserRoleId(user.getId(), defaultRole.get().getId(), null))
                    .build();
            userRoleRepository.save(userRole);
        }
    }

    private AuthResponse buildAuthResponse(String accessToken, String refreshToken, User user, Tenant tenant) {
        // Get user permissions and roles
        List<String> permissions = getUserPermissions(user.getId());
        List<String> roles = getUserRoles(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationInSeconds(accessToken))
                .expiresAt(jwtService.getExpirationDateTime(accessToken))
                .user(AuthResponse.UserInfo.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .phone(user.getPhone())
                        .isSuperAdmin(user.getIsSuperAdmin())
                        .status(user.getStatus())
                        .build())
                .tenant(AuthResponse.TenantInfo.builder()
                        .id(tenant.getId())
                        .name(tenant.getName())
                        .code(tenant.getCode())
                        .displayName(tenant.getDisplayName())
                        .plan(tenant.getPlan())
                        .status(tenant.getStatus())
                        .build())
                .permissions(permissions)
                .roles(roles)
                .build();
    }

    private List<String> getUserPermissions(Long userId) {
        return permissionRepository.findPermissionsByUserId(userId)
                .stream()
                .map(Permission::getCode)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<String> getUserRoles(Long userId) {
        return roleRepository.findRolesByUserId(userId)
                .stream()
                .map(Role::getName)
                .distinct()
                .collect(Collectors.toList());
    }

    private void recordFailedLoginAttempt(User user, String ipAddress, String deviceInfo, String reason) {
        AuthLoginAttempt attempt = AuthLoginAttempt.builder()
                .user(user)
                .email(user.getEmail())
                .ipAddress(ipAddress)
                .userAgent(deviceInfo)
                .isSuccess(false)
                .reason(reason)
                .createdAt(LocalDateTime.now())
                .build();
        authLoginAttemptRepository.save(attempt);
    }

    private void recordSuccessfulLoginAttempt(User user, String ipAddress, String deviceInfo) {
        AuthLoginAttempt attempt = AuthLoginAttempt.builder()
                .user(user)
                .email(user.getEmail())
                .ipAddress(ipAddress)
                .userAgent(deviceInfo)
                .isSuccess(true)
                .reason("Login successful")
                .createdAt(LocalDateTime.now())
                .build();
        authLoginAttemptRepository.save(attempt);
    }

    private void updateDeviceInfo(Long userId, String deviceInfo, String ipAddress) {
        Optional<AuthUserDevice> existingDevice = authUserDeviceRepository.findByUserId(userId);

        if (existingDevice.isPresent()) {
            AuthUserDevice device = existingDevice.get();
            device.setDeviceInfo(deviceInfo);
            device.setIpAddress(ipAddress);
            device.setLastActive(LocalDateTime.now());
            authUserDeviceRepository.save(device);
        } else {
            AuthUserDevice device = AuthUserDevice.builder()
                    .id(userId)
                    .deviceInfo(deviceInfo)
                    .ipAddress(ipAddress)
                    .lastActive(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .build();
            authUserDeviceRepository.save(device);
        }
    }
}
