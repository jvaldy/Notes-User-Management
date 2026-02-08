package com.example.usermanagement.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

/**
 * Logs 403 events (authenticated but forbidden).
 */
public class LoggingAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(LoggingAccessDeniedHandler.class);

    private final SecurityEventLogger securityEventLogger;
    private final String redirectPath;

    public LoggingAccessDeniedHandler(SecurityEventLogger securityEventLogger, String redirectPath) {
        this.securityEventLogger = securityEventLogger;
        this.redirectPath = redirectPath;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {

        String ip = securityEventLogger.resolveClientIp(request);
        String path = securityEventLogger.safePath(request);

        String user = (request.getUserPrincipal() != null) ? request.getUserPrincipal().getName() : "unknown";

        log.warn("Access denied (403) user='{}' ip='{}' path='{}'", user, ip, path);

        // Keep the UX you already have: redirect to /access-denied
        response.sendRedirect(redirectPath);
    }
}
