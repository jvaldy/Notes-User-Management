package com.example.usermanagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Logs basic suspicious patterns (best effort).
 * This is NOT a WAF, only a lab-friendly detection mechanism.
 */
public class SuspiciousRequestFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SuspiciousRequestFilter.class);

    private final SecurityEventLogger securityEventLogger;

    // Simple patterns: traversal, script tags, SQL meta, encoded traversal
    private static final Pattern SUSPICIOUS = Pattern.compile(
            "(\\.\\./|%2e%2e%2f|<script|%3cscript|union\\s+select|or\\s+1=1|\\bselect\\b.*\\bfrom\\b|\\bdrop\\b\\s+\\btable\\b)",
            Pattern.CASE_INSENSITIVE
    );

    public SuspiciousRequestFilter(SecurityEventLogger securityEventLogger) {
        this.securityEventLogger = securityEventLogger;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = securityEventLogger.safePath(request);

        // Only inspect URI + query string (avoid body)
        if (SUSPICIOUS.matcher(path).find()) {
            String ip = securityEventLogger.resolveClientIp(request);
            String user = (request.getUserPrincipal() != null) ? request.getUserPrincipal().getName() : "anonymous";

            log.warn("Suspicious request detected user='{}' ip='{}' path='{}'", user, ip, path);
        }

        filterChain.doFilter(request, response);
    }
}
