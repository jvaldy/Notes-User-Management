package com.example.usermanagement.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory login rate limiter.
 * Key can be (ip + email) to reduce false positives.
 *
 * Note: In-memory is OK for a lab. In real life, use Redis.
 */
@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long BLOCK_SECONDS = 60; // 1 minutes

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        Attempt attempt = attempts.get(key);

        if (attempt == null) {
            return false;
        }

        if (attempt.blockedUntilEpochSeconds == 0) {
            return false;
        }

        long now = Instant.now().getEpochSecond();
        if (now >= attempt.blockedUntilEpochSeconds) {
            attempts.remove(key);
            return false;
        }

        return true;
    }

    public void onLoginFailure(String key) {
        Attempt attempt = attempts.computeIfAbsent(key, k -> new Attempt());
        attempt.failCount++;

        if (attempt.failCount >= MAX_ATTEMPTS) {
            attempt.blockedUntilEpochSeconds = Instant.now().getEpochSecond() + BLOCK_SECONDS;
        }
    }

    public void onLoginSuccess(String key) {
        attempts.remove(key);
    }

    private static class Attempt {
        int failCount = 0;
        long blockedUntilEpochSeconds = 0;
    }
}
