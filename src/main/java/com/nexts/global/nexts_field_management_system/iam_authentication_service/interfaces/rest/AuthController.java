package com.nexts.global.nexts_field_management_system.iam_authentication_service.interfaces.rest;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.AuthRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.AuthResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.RefreshTokenRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.RegisterRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.dto.auth.TokenVerifyRequest;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service.AuthenticationService;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.dto.ApiResponse;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception.AuthenticationException;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.exception.BusinessException;
import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.utils.ResponseUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Register a new user account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {

        log.info("Register request received for email: {}", request.getEmail());

        // Extract client info
        request.setIpAddress(getClientIpAddress(httpRequest));
        request.setDeviceInfo(getUserAgent(httpRequest));

        try {
            AuthResponse response = authenticationService.register(request);
            return ResponseUtils.created(response, "User registered successfully", httpRequest);
        } catch (BusinessException e) {
            log.warn("Registration failed: {}", e.getMessage());
            throw e;
        }
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return access token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody AuthRequest request,
            HttpServletRequest httpRequest) {

        log.info("Login request received for email: {}", request.getEmail());

        // Extract client info
        request.setIpAddress(getClientIpAddress(httpRequest));
        request.setDeviceInfo(getUserAgent(httpRequest));

        try {
            AuthResponse response = authenticationService.login(request);
            return ResponseUtils.success(response, "Login successful", httpRequest);
        } catch (AuthenticationException e) {
            log.warn("Login failed for email {}: {}", request.getEmail(), e.getMessage());
            throw e;
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Get new access token using refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest) {

        log.info("Token refresh request received");

        try {
            AuthResponse response = authenticationService.refreshToken(request);
            return ResponseUtils.success(response, "Token refreshed successfully", httpRequest);
        } catch (AuthenticationException e) {
            log.warn("Token refresh failed: {}", e.getMessage());
            throw e;
        }
    }

    @PostMapping("/verify")
    @Operation(summary = "Verify token", description = "Verify access token and return user info")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyToken(@Valid @RequestBody TokenVerifyRequest request,
            HttpServletRequest httpRequest) {

        log.info("Token verification request received");

        try {
            AuthResponse response = authenticationService.verifyToken(request);
            return ResponseUtils.success(response, "Token verified successfully", httpRequest);
        } catch (AuthenticationException e) {
            log.warn("Token verification failed: {}", e.getMessage());
            throw e;
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Invalidate refresh token")
    public ResponseEntity<ApiResponse<Map<String, String>>> logout(@RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {

        String refreshToken = request.get("refreshToken");
        if (refreshToken == null) {
            throw new AuthenticationException("Refresh token is required");
        }

        log.info("Logout request received");

        try {
            authenticationService.logout(refreshToken);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Logout successful");
            return ResponseUtils.success(response, "Logout successful", httpRequest);
        } catch (Exception e) {
            log.warn("Logout failed: {}", e.getMessage());
            throw new AuthenticationException("Logout failed");
        }
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check authentication service health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health(HttpServletRequest httpRequest) {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "IAM Authentication Service");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseUtils.success(response, "Service is healthy", httpRequest);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    private String getUserAgent(HttpServletRequest request) {
        return request.getHeader("User-Agent");
    }
}
