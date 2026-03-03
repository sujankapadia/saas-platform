package com.saasplatform.starter.auth;

import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

public class AuthService {

    private final SaasUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(SaasUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered: " + request.email());
        }

        String tenantId = UUID.randomUUID().toString();

        var user = new SaasUser();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setTenantId(tenantId);
        user.setRoles("USER");
        user.setEnabled(true);
        user.setCreatedAt(Instant.now());

        user = userRepository.save(user);

        String token = tokenProvider.generateToken(
                user.getId().toString(), tenantId, user.getEmail(), user.getRoles());
        String refreshToken = tokenProvider.generateRefreshToken(
                user.getId().toString(), tenantId);

        return new AuthResponse(token, refreshToken, user.getId().toString(), tenantId);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        var user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (!user.isEnabled()) {
            throw new IllegalArgumentException("Account is disabled");
        }

        String token = tokenProvider.generateToken(
                user.getId().toString(), user.getTenantId(), user.getEmail(), user.getRoles());
        String refreshToken = tokenProvider.generateRefreshToken(
                user.getId().toString(), user.getTenantId());

        return new AuthResponse(token, refreshToken, user.getId().toString(), user.getTenantId());
    }

    public AuthResponse refresh(RefreshRequest request) {
        if (!tokenProvider.validateToken(request.refreshToken())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        var claims = tokenProvider.parseToken(request.refreshToken());
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new IllegalArgumentException("Not a refresh token");
        }

        String userId = claims.getSubject();
        String tenantId = claims.get("tenantId", String.class);

        var user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String token = tokenProvider.generateToken(
                userId, tenantId, user.getEmail(), user.getRoles());
        String newRefreshToken = tokenProvider.generateRefreshToken(userId, tenantId);

        return new AuthResponse(token, newRefreshToken, userId, tenantId);
    }

    public record RegisterRequest(String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record RefreshRequest(String refreshToken) {}
    public record AuthResponse(String token, String refreshToken, String userId, String tenantId) {}
}
