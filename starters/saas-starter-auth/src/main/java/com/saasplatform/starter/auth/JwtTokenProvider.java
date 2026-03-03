package com.saasplatform.starter.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey key;
    private final AuthProperties properties;

    public JwtTokenProvider(AuthProperties properties) {
        this.properties = properties;
        if (properties.getSecret() != null && !properties.getSecret().isBlank()) {
            byte[] keyBytes = Base64.getDecoder().decode(properties.getSecret());
            this.key = Keys.hmacShaKeyFor(keyBytes);
        } else {
            log.warn("No saas.auth.secret configured — generating random key. Tokens will not survive restarts.");
            this.key = Jwts.SIG.HS256.key().build();
        }
    }

    public String generateToken(String userId, String tenantId, String email, String roles) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + properties.getTokenExpirationMs());

        return Jwts.builder()
                .subject(userId)
                .issuer(properties.getIssuer())
                .issuedAt(now)
                .expiration(expiry)
                .claim("tenantId", tenantId)
                .claim("email", email)
                .claim("roles", roles)
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(String userId, String tenantId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + properties.getRefreshTokenExpirationMs());

        return Jwts.builder()
                .subject(userId)
                .issuer(properties.getIssuer())
                .issuedAt(now)
                .expiration(expiry)
                .claim("tenantId", tenantId)
                .claim("type", "refresh")
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}
