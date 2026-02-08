package com.example.usermanagement.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Listens to Spring Security authentication events.
 * We count failures/success and avoid logging secrets.
 */
@Component
public class AuthenticationEventsListener {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationEventsListener.class);

    private final LoginAttemptService loginAttemptService;
    private final HttpServletRequest request;

    public AuthenticationEventsListener(LoginAttemptService loginAttemptService, HttpServletRequest request) {
        this.loginAttemptService = loginAttemptService;
        this.request = request;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String ip = resolveClientIp();
        String email = event.getAuthentication().getName();

        String key = ip + "|" + email.trim().toLowerCase();
        loginAttemptService.onLoginSuccess(key);

        log.info("Login success for user='{}' ip='{}'", email, ip);
    }

    @EventListener
    public void onBadCredentials(AuthenticationFailureBadCredentialsEvent event) {
        String ip = resolveClientIp();
        String email = String.valueOf(event.getAuthentication().getPrincipal());

        String key = ip + "|" + email.trim().toLowerCase();
        loginAttemptService.onLoginFailure(key);

        log.warn("Login failure (bad credentials) for user='{}' ip='{}'", email, ip);
    }

    private String resolveClientIp() {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
