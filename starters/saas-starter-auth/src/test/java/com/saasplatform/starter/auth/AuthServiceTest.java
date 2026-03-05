package com.saasplatform.starter.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    private AuthService authService;
    private StubAuthUserService userService;
    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        userService = new StubAuthUserService();
        passwordEncoder = new BCryptPasswordEncoder();

        var props = new AuthProperties();
        props.setTokenExpirationMs(3600000);
        props.setRefreshTokenExpirationMs(86400000);
        props.setIssuer("test");
        tokenProvider = new JwtTokenProvider(props);

        authService = new AuthService(userService, passwordEncoder, tokenProvider);
    }

    @Test
    void registerShouldCreateUserAndReturnTokens() {
        var response = authService.register(new AuthService.RegisterRequest("alice@acme.com", "secret"));

        assertThat(response.token()).isNotBlank();
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.userId()).isNotBlank();
        assertThat(response.tenantId()).isNotBlank();
        assertThat(userService.existsByEmail("alice@acme.com")).isTrue();
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        authService.register(new AuthService.RegisterRequest("alice@acme.com", "secret"));

        assertThatThrownBy(() -> authService.register(new AuthService.RegisterRequest("alice@acme.com", "other")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void loginShouldReturnTokensForValidCredentials() {
        authService.register(new AuthService.RegisterRequest("alice@acme.com", "secret"));

        var response = authService.login(new AuthService.LoginRequest("alice@acme.com", "secret"));

        assertThat(response.token()).isNotBlank();
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.userId()).isNotBlank();
    }

    @Test
    void loginShouldRejectWrongPassword() {
        authService.register(new AuthService.RegisterRequest("alice@acme.com", "secret"));

        assertThatThrownBy(() -> authService.login(new AuthService.LoginRequest("alice@acme.com", "wrong")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid credentials");
    }

    @Test
    void loginShouldRejectUnknownEmail() {
        assertThatThrownBy(() -> authService.login(new AuthService.LoginRequest("nobody@acme.com", "secret")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid credentials");
    }

    @Test
    void loginShouldRejectDisabledAccount() {
        authService.register(new AuthService.RegisterRequest("alice@acme.com", "secret"));
        userService.disableUser("alice@acme.com");

        assertThatThrownBy(() -> authService.login(new AuthService.LoginRequest("alice@acme.com", "secret")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("disabled");
    }

    @Test
    void refreshShouldReturnNewTokens() {
        var registerResponse = authService.register(new AuthService.RegisterRequest("alice@acme.com", "secret"));

        var response = authService.refresh(new AuthService.RefreshRequest(registerResponse.refreshToken()));

        assertThat(response.token()).isNotBlank();
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.userId()).isEqualTo(registerResponse.userId());
        assertThat(response.tenantId()).isEqualTo(registerResponse.tenantId());
    }

    @Test
    void refreshShouldRejectAccessToken() {
        var registerResponse = authService.register(new AuthService.RegisterRequest("alice@acme.com", "secret"));

        assertThatThrownBy(() -> authService.refresh(new AuthService.RefreshRequest(registerResponse.token())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Not a refresh token");
    }

    @Test
    void refreshShouldRejectInvalidToken() {
        assertThatThrownBy(() -> authService.refresh(new AuthService.RefreshRequest("invalid.token.here")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid refresh token");
    }

    /**
     * In-memory stub of AuthUserService for unit testing.
     */
    static class StubAuthUserService implements AuthUserService {

        private final Map<String, AuthUserDetails> byEmail = new HashMap<>();
        private final Map<String, AuthUserDetails> byId = new HashMap<>();

        @Override
        public boolean existsByEmail(String email) {
            return byEmail.containsKey(email);
        }

        @Override
        public AuthUserDetails createUser(String email, String encodedPassword) {
            String userId = UUID.randomUUID().toString();
            String tenantId = UUID.randomUUID().toString();
            var details = new AuthUserDetails(userId, email, encodedPassword, tenantId, "USER", true);
            byEmail.put(email, details);
            byId.put(userId, details);
            return details;
        }

        @Override
        public Optional<AuthUserDetails> findByEmail(String email) {
            return Optional.ofNullable(byEmail.get(email));
        }

        @Override
        public Optional<AuthUserDetails> findById(String userId) {
            return Optional.ofNullable(byId.get(userId));
        }

        void disableUser(String email) {
            var user = byEmail.get(email);
            if (user != null) {
                var disabled = new AuthUserDetails(user.userId(), user.email(), user.passwordHash(),
                        user.tenantId(), user.roles(), false);
                byEmail.put(email, disabled);
                byId.put(user.userId(), disabled);
            }
        }
    }
}
