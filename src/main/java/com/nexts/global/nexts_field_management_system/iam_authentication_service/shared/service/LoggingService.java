package com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.service;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Service for centralized logging with MDC support
 */
@Service
public class LoggingService {

    private static final Logger logger = LoggerFactory.getLogger(LoggingService.class);

    // MDC Keys
    public static final String REQUEST_ID = "requestId";
    public static final String USER_ID = "userId";
    public static final String SESSION_ID = "sessionId";
    public static final String IP_ADDRESS = "ipAddress";
    public static final String USER_AGENT = "userAgent";
    public static final String ENDPOINT = "endpoint";
    public static final String METHOD = "method";
    public static final String RESPONSE_TIME = "responseTime";
    public static final String STATUS_CODE = "statusCode";

    /**
     * Initialize MDC for a new request
     */
    public void initializeRequestContext(HttpServletRequest request) {
        String requestId = UUID.randomUUID().toString();
        MDC.put(REQUEST_ID, requestId);
        MDC.put(IP_ADDRESS, getClientIpAddress(request));
        MDC.put(USER_AGENT, request.getHeader("User-Agent"));
        MDC.put(ENDPOINT, request.getRequestURI());
        MDC.put(METHOD, request.getMethod());

        logger.info("Request started - {} {}", request.getMethod(), request.getRequestURI());
    }

    /**
     * Set user context in MDC
     */
    public void setUserContext(String userId, String sessionId) {
        if (userId != null) {
            MDC.put(USER_ID, userId);
        }
        if (sessionId != null) {
            MDC.put(SESSION_ID, sessionId);
        }
    }

    /**
     * Set response context in MDC
     */
    public void setResponseContext(int statusCode, long responseTime) {
        MDC.put(STATUS_CODE, String.valueOf(statusCode));
        MDC.put(RESPONSE_TIME, String.valueOf(responseTime));
    }

    /**
     * Log request completion
     */
    public void logRequestCompletion() {
        logger.info("Request completed - Status: {}, Response Time: {}ms",
                MDC.get(STATUS_CODE), MDC.get(RESPONSE_TIME));
    }

    /**
     * Log authentication event
     */
    public void logAuthenticationEvent(String event, String email, boolean success, String details) {
        try {
            logger.info("Authentication event - Event: {}, Email: {}, Success: {}, Details: {}",
                    event, email, success, details);
        } catch (Exception e) {
            // Fallback to simple logging if structured logging fails
            System.err.println(String.format("AUTH_EVENT: %s | %s | %s | %s", event, email, success, details));
        }
    }

    /**
     * Log business event
     */
    public void logBusinessEvent(String event, String entity, String entityId, String details) {
        try {
            logger.info("Business event - Event: {}, Entity: {}, EntityId: {}, Details: {}",
                    event, entity, entityId, details);
        } catch (Exception e) {
            // Fallback to simple logging if structured logging fails
            System.err.println(String.format("BUSINESS_EVENT: %s | %s | %s | %s", event, entity, entityId, details));
        }
    }

    /**
     * Log security event
     */
    public void logSecurityEvent(String event, String details, String severity) {
        try {
            logger.warn("Security event - Event: {}, Details: {}, Severity: {}",
                    event, details, severity);
        } catch (Exception e) {
            // Fallback to simple logging if structured logging fails
            System.err.println(String.format("SECURITY_EVENT: %s | %s | %s", event, details, severity));
        }
    }

    /**
     * Log performance metric
     */
    public void logPerformanceMetric(String operation, long duration, String details) {
        logger.info("Performance metric - Operation: {}, Duration: {}ms, Details: {}",
                operation, duration, details);
    }

    /**
     * Log error with context
     */
    public void logError(String message, Throwable throwable, String context) {
        logger.error("Error occurred - Message: {}, Context: {}, Exception: {}",
                message, context, throwable.getMessage(), throwable);
    }

    /**
     * Clear MDC context
     */
    public void clearContext() {
        MDC.clear();
    }

    /**
     * Get client IP address from request
     */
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
}
