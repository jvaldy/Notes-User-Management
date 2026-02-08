package com.example.usermanagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Blocks login requests when too many failures are detected.
 * Works for formLogin POST.
 */
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginAttemptService loginAttemptService;
    private final String loginProcessingPath;

    public LoginRateLimitFilter(LoginAttemptService loginAttemptService, String loginProcessingPath) {
        this.loginAttemptService = loginAttemptService;
        this.loginProcessingPath = loginProcessingPath;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod()) && request.getServletPath().equals(loginProcessingPath));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String ip = resolveClientIp(request);

        // Must match formLogin().usernameParameter("email") + <input name="email">
        String email = request.getParameter("email");

        String key = buildKey(ip, email);

        if (loginAttemptService.isBlocked(key)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Too many login attempts. Try again later.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String buildKey(String ip, String email) {
        String safeEmail = (StringUtils.hasText(email)) ? email.trim().toLowerCase() : "unknown";
        return ip + "|" + safeEmail;
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
