package com.alanyaholidays.edu.platform.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.PrintWriter;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RateLimitFilterTest {

    private final RateLimitService rateLimitService = mock(RateLimitService.class);
    private final JwtUtil jwtUtil = mock(JwtUtil.class);
    private final RateLimitFilter filter = new RateLimitFilter(rateLimitService, jwtUtil);

    @BeforeEach
    void resetContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_nonLimitedPath_shouldContinue() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getRequestURI()).thenReturn("/courses");

        filter.doFilterInternal(req, resp, chain);

        verify(chain).doFilter(req, resp);
    }

    @Test
    void doFilterInternal_noUser_shouldReturn401() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        PrintWriter writer = mock(PrintWriter.class);

        when(req.getRequestURI()).thenReturn("/execute/java");
        when(resp.getWriter()).thenReturn(writer);

        filter.doFilterInternal(req, resp, chain);

        verify(resp).setStatus(401);
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    void doFilterInternal_allowed_shouldContinueWithHeader() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        UUID userId = UUID.randomUUID();

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userId);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(req.getRequestURI()).thenReturn("/execute/java");
        when(rateLimitService.isAllowed(userId)).thenReturn(true);
        when(rateLimitService.getRemainingRequests(userId)).thenReturn(5);

        filter.doFilterInternal(req, resp, chain);

        verify(resp).setHeader("X-RateLimit-Remaining", "5");
        verify(chain).doFilter(req, resp);
    }

    @Test
    void doFilterInternal_denied_shouldReturn429() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        PrintWriter writer = mock(PrintWriter.class);
        UUID userId = UUID.randomUUID();

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userId);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(req.getRequestURI()).thenReturn("/submissions");
        when(resp.getWriter()).thenReturn(writer);
        when(rateLimitService.isAllowed(userId)).thenReturn(false);

        filter.doFilterInternal(req, resp, chain);

        verify(resp).setStatus(429);
        verify(resp).setHeader("X-RateLimit-Remaining", "0");
        verify(chain, never()).doFilter(req, resp);
    }
}
