package com.example.ProjectSpringBoot.Security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final Logger logger = LoggerFactory.getLogger(LoginAttemptService.class);
    private static final int MAX_ATTEMPTS = 5;
    private static final long BLOCK_TIME_MS = 5 * 60_000; // 5 minuter

    private final Map<String, AttemptInfo> attemptsCache = new ConcurrentHashMap<>();

    public void loginFailed(String key) {
        AttemptInfo attempt = attemptsCache.computeIfAbsent(key, k -> new AttemptInfo());
        attempt.increment();

        // strukturerad loggning för säkerhetshändelser
        logger.warn("event=login status=failed ip={} attempts={}",
                key,
                attempt.count);
    }

    public void loginSucceeded(String key) {
        attemptsCache.remove(key);
    }

    public boolean isBlocked(String key) {
        AttemptInfo attempt = attemptsCache.get(key);
        if (attempt == null) return false;

        if (attempt.timestamp.plusMillis(BLOCK_TIME_MS).isBefore(Instant.now())) {
            attemptsCache.remove(key);
            return false;
        }

        return attempt.count >= MAX_ATTEMPTS;
    }

    private static class AttemptInfo {
        int count = 0;
        Instant timestamp = Instant.now();

        void increment() {
            count++;
            timestamp = Instant.now();
        }
    }

}


