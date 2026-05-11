package com.alanyaholidays.edu.platform.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final Map<String, RequestWindow> userWindows = new ConcurrentHashMap<>();
    private final int maxRequests;
    private final Duration windowDuration;

    public RateLimitService(
        @Value("${rate-limit.max-requests:10}") int maxRequests,
        @Value("${rate-limit.window-minutes:1}") int windowMinutes
    ) {
        this.maxRequests = maxRequests;
        this.windowDuration = Duration.ofMinutes(windowMinutes);
    }

    public boolean isAllowed(UUID userId) {
        return isAllowed(userId.toString());
    }

    public boolean isAllowed(String key) {
        Instant now = Instant.now();
        RequestWindow window = userWindows.computeIfAbsent(key, k -> new RequestWindow(now));

        synchronized (window) {
            if (Duration.between(window.startTime, now).compareTo(windowDuration) > 0) {
                window.startTime = now;
                window.count = 0;
            }
            if (window.count >= maxRequests) {
                return false;
            }
            window.count++;
            return true;
        }
    }

    public int getRemainingRequests(UUID userId) {
        String key = userId.toString();
        Instant now = Instant.now();
        RequestWindow window = userWindows.get(key);
        if (window == null) {
            return maxRequests;
        }
        synchronized (window) {
            if (Duration.between(window.startTime, now).compareTo(windowDuration) > 0) {
                return maxRequests;
            }
            return Math.max(0, maxRequests - window.count);
        }
    }

    private static class RequestWindow {
        Instant startTime;
        int count;

        RequestWindow(Instant startTime) {
            this.startTime = startTime;
            this.count = 0;
        }
    }
}
