package com.alanyaholidays.edu.platform.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private static final String SECRET = "this-is-a-very-long-secret-key-for-testing-jwt-util-12345";
    private JwtUtil jwtUtil;
    private UUID userId;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET, 86400000L);
        userId = UUID.randomUUID();
    }

    @Test
    void constructor_shouldThrowWhenSecretIsNull() {
        assertThatThrownBy(() -> new JwtUtil(null, 86400000L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("JWT secret is not configured");
    }

    @Test
    void constructor_shouldThrowWhenSecretIsBlank() {
        assertThatThrownBy(() -> new JwtUtil("   ", 86400000L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("JWT secret is not configured");
    }

    @Test
    void constructor_shouldThrowWhenSecretIsTooShort() {
        assertThatThrownBy(() -> new JwtUtil("short", 86400000L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("at least 32 bytes");
    }

    @Test
    void generateToken_shouldCreateValidToken() {
        String token = jwtUtil.generateToken(userId, "test@example.com", "STUDENT");

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.isTokenValid(token)).isTrue();
    }

    @Test
    void extractUserId_shouldReturnCorrectId() {
        String token = jwtUtil.generateToken(userId, "test@example.com", "STUDENT");

        UUID extracted = jwtUtil.extractUserId(token);

        assertThat(extracted).isEqualTo(userId);
    }

    @Test
    void extractRole_shouldReturnCorrectRole() {
        String token = jwtUtil.generateToken(userId, "test@example.com", "INSTRUCTOR");

        String role = jwtUtil.extractRole(token);

        assertThat(role).isEqualTo("INSTRUCTOR");
    }

    @Test
    void parseToken_shouldContainEmail() {
        String token = jwtUtil.generateToken(userId, "test@example.com", "STUDENT");

        Claims claims = jwtUtil.parseToken(token);

        assertThat(claims.get("email", String.class)).isEqualTo("test@example.com");
    }

    @Test
    void isTokenValid_shouldReturnFalseForInvalidToken() {
        assertThat(jwtUtil.isTokenValid("invalid-token")).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForTamperedToken() {
        String token = jwtUtil.generateToken(userId, "test@example.com", "STUDENT");
        String tampered = token.substring(0, token.length() - 5) + "xxxxx";

        assertThat(jwtUtil.isTokenValid(tampered)).isFalse();
    }
}
