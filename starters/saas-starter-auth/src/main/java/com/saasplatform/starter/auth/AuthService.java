package com.saasplatform.starter.auth;

import org.springframework.security.crypto.password.PasswordEncoder;

public class AuthService {

    private final AuthUserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(AuthUserService userService,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userService.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered: " + request.email());
        }

        String encoded = passwordEncoder.encode(request.password());
        var user = userService.createUser(request.email(), encoded);

        String token = tokenProvider.generateToken(
                user.userId(), user.tenantId(), user.email(), user.roles());
        String refreshToken = tokenProvider.generateRefreshToken(
                user.userId(), user.tenantId());

        return new AuthResponse(token, refreshToken, user.userId(), user.tenantId());
    }

    public AuthResponse login(LoginRequest request) {
        var user = userService.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (!user.enabled()) {
            throw new IllegalArgumentException("Account is disabled");
        }

        String token = tokenProvider.generateToken(
                user.userId(), user.tenantId(), user.email(), user.roles());
        String refreshToken = tokenProvider.generateRefreshToken(
                user.userId(), user.tenantId());

        return new AuthResponse(token, refreshToken, user.userId(), user.tenantId());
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

        var user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String token = tokenProvider.generateToken(
                userId, tenantId, user.email(), user.roles());
        String newRefreshToken = tokenProvider.generateRefreshToken(userId, tenantId);

        return new AuthResponse(token, newRefreshToken, userId, tenantId);
    }

    public record RegisterRequest(String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record RefreshRequest(String refreshToken) {}
    public record AuthResponse(String token, String refreshToken, String userId, String tenantId) {}
}
