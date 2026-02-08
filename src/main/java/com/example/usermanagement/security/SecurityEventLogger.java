package com.example.usermanagement.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Centralized helper to log security events without leaking sensitive data.
 */
@Component
public class SecurityEventLogger {

    public String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    public String safePath(HttpServletRequest request) {
        // Only log path + query string (avoid headers/cookies)
        String uri = request.getRequestURI();
        String qs = request.getQueryString();
        return (qs == null) ? uri : uri + "?" + qs;
    }
}
