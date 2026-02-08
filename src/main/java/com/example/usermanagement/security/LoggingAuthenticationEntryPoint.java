package com.example.usermanagement.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

/**
 * Logs 401 events (not authenticated).
 * For a formLogin app, we redirect to /login.
 */
public class LoggingAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log = LoggerFactory.getLogger(LoggingAuthenticationEntryPoint.class);

    private final SecurityEventLogger securityEventLogger;
    private final String loginPage;

    public LoggingAuthenticationEntryPoint(SecurityEventLogger securityEventLogger, String loginPage) {
        this.securityEventLogger = securityEventLogger;
        this.loginPage = loginPage;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {

        String ip = securityEventLogger.resolveClientIp(request);
        String path = securityEventLogger.safePath(request);

        log.info("Unauthorized access (401) ip='{}' path='{}'", ip, path);

        response.sendRedirect(loginPage);
    }
}
