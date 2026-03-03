package com.saasplatform.starter.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        var props = new AuthProperties();
        props.setTokenExpirationMs(3600000);
        props.setRefreshTokenExpirationMs(86400000);
        props.setIssuer("test");
        // No secret set — will generate random key
        tokenProvider = new JwtTokenProvider(props);
    }

    @Test
    void shouldGenerateAndValidateToken() {
        String token = tokenProvider.generateToken("user-1", "tenant-1", "test@example.com", "USER");

        assertThat(tokenProvider.validateToken(token)).isTrue();

        Claims claims = tokenProvider.parseToken(token);
        assertThat(claims.getSubject()).isEqualTo("user-1");
        assertThat(claims.get("tenantId", String.class)).isEqualTo("tenant-1");
        assertThat(claims.get("email", String.class)).isEqualTo("test@example.com");
        assertThat(claims.get("roles", String.class)).isEqualTo("USER");
        assertThat(claims.getIssuer()).isEqualTo("test");
    }

    @Test
    void shouldGenerateRefreshToken() {
        String token = tokenProvider.generateRefreshToken("user-1", "tenant-1");

        assertThat(tokenProvider.validateToken(token)).isTrue();

        Claims claims = tokenProvider.parseToken(token);
        assertThat(claims.getSubject()).isEqualTo("user-1");
        assertThat(claims.get("tenantId", String.class)).isEqualTo("tenant-1");
        assertThat(claims.get("type", String.class)).isEqualTo("refresh");
    }

    @Test
    void shouldRejectInvalidToken() {
        assertThat(tokenProvider.validateToken("invalid.token.here")).isFalse();
    }

    @Test
    void shouldRejectNullToken() {
        assertThat(tokenProvider.validateToken(null)).isFalse();
    }
}
