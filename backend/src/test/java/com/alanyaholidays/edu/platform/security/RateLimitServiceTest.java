package com.alanyaholidays.edu.platform.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitServiceTest {

    private RateLimitService rateLimitService;
    private UUID userId;

    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitService(3, 1);
        userId = UUID.randomUUID();
    }

    @Test
    void isAllowed_shouldReturnTrueWithinLimit() {
        assertThat(rateLimitService.isAllowed(userId)).isTrue();
        assertThat(rateLimitService.isAllowed(userId)).isTrue();
        assertThat(rateLimitService.isAllowed(userId)).isTrue();
    }

    @Test
    void isAllowed_shouldReturnFalseAfterLimitExceeded() {
        rateLimitService.isAllowed(userId);
        rateLimitService.isAllowed(userId);
        rateLimitService.isAllowed(userId);

        assertThat(rateLimitService.isAllowed(userId)).isFalse();
    }

    @Test
    void getRemainingRequests_shouldDecrementWithEachRequest() {
        assertThat(rateLimitService.getRemainingRequests(userId)).isEqualTo(3);
        rateLimitService.isAllowed(userId);
        assertThat(rateLimitService.getRemainingRequests(userId)).isEqualTo(2);
        rateLimitService.isAllowed(userId);
        assertThat(rateLimitService.getRemainingRequests(userId)).isEqualTo(1);
    }

    @Test
    void getRemainingRequests_shouldReturnZeroAfterLimit() {
        rateLimitService.isAllowed(userId);
        rateLimitService.isAllowed(userId);
        rateLimitService.isAllowed(userId);
        rateLimitService.isAllowed(userId);

        assertThat(rateLimitService.getRemainingRequests(userId)).isEqualTo(0);
    }

    @Test
    void isAllowed_shouldTrackDifferentUsersIndependently() {
        UUID otherUser = UUID.randomUUID();

        rateLimitService.isAllowed(userId);
        rateLimitService.isAllowed(userId);
        rateLimitService.isAllowed(userId);

        assertThat(rateLimitService.isAllowed(otherUser)).isTrue();
    }
}
