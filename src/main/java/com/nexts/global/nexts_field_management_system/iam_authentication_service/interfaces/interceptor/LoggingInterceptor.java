package com.nexts.global.nexts_field_management_system.iam_authentication_service.interfaces.interceptor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.shared.service.LoggingService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Interceptor for logging all HTTP requests and responses
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LoggingInterceptor implements HandlerInterceptor {

    private final LoggingService loggingService;
    private static final String START_TIME = "startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Record start time
        request.setAttribute(START_TIME, LocalDateTime.now());

        // Initialize logging context
        loggingService.initializeRequestContext(request);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, @Nullable Exception ex) {

        try {
            // Calculate response time
            LocalDateTime startTime = (LocalDateTime) request.getAttribute(START_TIME);
            long responseTime = startTime != null
                    ? ChronoUnit.MILLIS.between(startTime, LocalDateTime.now()) : 0;

            // Set response context
            loggingService.setResponseContext(response.getStatus(), responseTime);

            // Log request completion
            loggingService.logRequestCompletion();

            // Log error if exception occurred
            if (ex != null) {
                loggingService.logError("Request failed with exception", ex,
                        request.getRequestURI());
            }

        } finally {
            // Clear MDC context
            loggingService.clearContext();
        }
    }
}
