package com.example.usermanagement.config;

import com.example.usermanagement.security.LoginAttemptService;
import com.example.usermanagement.security.LoginRateLimitFilter;
import com.example.usermanagement.security.LoggingAccessDeniedHandler;
import com.example.usermanagement.security.LoggingAuthenticationEntryPoint;
import com.example.usermanagement.security.SecurityEventLogger;
import com.example.usermanagement.security.SuspiciousRequestFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final RoleBasedAuthenticationSuccessHandler successHandler;
    private final LoginAttemptService loginAttemptService;
    private final SecurityEventLogger securityEventLogger;

    public SecurityConfig(
            RoleBasedAuthenticationSuccessHandler successHandler,
            LoginAttemptService loginAttemptService,
            SecurityEventLogger securityEventLogger
    ) {
        this.successHandler = successHandler;
        this.loginAttemptService = loginAttemptService;
        this.securityEventLogger = securityEventLogger;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // IMPORTANT: Must match formLogin().loginProcessingUrl(...)
        String loginProcessingPath = "/login";

        http
                // ---------- Authorization rules ----------
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/hello", "/register", "/css/**", "/access-denied", "/error").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/notes/**").hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated()
                )

                // ---------- Security headers (Lab 13) ----------
                .headers(headers -> headers
                        // X-Content-Type-Options: nosniff
                        .contentTypeOptions(contentTypeOptions -> {})
                        // X-Frame-Options: DENY
                        .frameOptions(frameOptions -> frameOptions.deny())
                        // Referrer-Policy: strict-origin-when-cross-origin
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                        )
                        // Cache-Control: no-cache, no-store, must-revalidate
                        .cacheControl(cache -> {})
                        // Content-Security-Policy (compatible with inline <style> in templates)
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; " +
                                        "style-src 'self' 'unsafe-inline'; " +
                                        "img-src 'self' data:; " +
                                        "object-src 'none'; " +
                                        "base-uri 'self'; " +
                                        "frame-ancestors 'none'"
                        ))
                )

                // ---------- Session hardening ----------
                .sessionManagement(session -> {
                    // Prevent session fixation: new session after login
                    session.sessionFixation(fixation -> fixation.migrateSession());

                    // Clear UX when session is invalid/expired
                    session.invalidSessionUrl("/login?expired=true");

                    // Limit to 1 concurrent session per user
                    session.maximumSessions(1)
                            .maxSessionsPreventsLogin(false); // false = kick old session, allow new login
                })

                // ---------- Suspicious request logging (best effort) ----------
                .addFilterBefore(
                        new SuspiciousRequestFilter(securityEventLogger),
                        UsernamePasswordAuthenticationFilter.class
                )

                // ---------- Rate limiting for login (before auth) ----------
                .addFilterBefore(
                        new LoginRateLimitFilter(loginAttemptService, loginProcessingPath),
                        UsernamePasswordAuthenticationFilter.class
                )

                // ---------- Form login ----------
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl(loginProcessingPath)
                        // Match <input name="email"> in login.html
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(successHandler)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                // ---------- 401/403 handling + logging ----------
                .exceptionHandling(ex -> ex
                        // 403 (authenticated but forbidden)
                        .accessDeniedHandler(new LoggingAccessDeniedHandler(securityEventLogger, "/access-denied"))
                        // 401 (not authenticated)
                        .authenticationEntryPoint(new LoggingAuthenticationEntryPoint(securityEventLogger, "/login"))
                )

                // ---------- Logout ----------
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }

    /**
     * Required for concurrent session control to properly detect session destruction events.
     */
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt default strength is OK for lab, can be increased if needed.
        return new BCryptPasswordEncoder();
    }
}
