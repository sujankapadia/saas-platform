package com.saasplatform.starter.auth;

import java.util.Optional;

public interface AuthUserService {

    record AuthUserDetails(String userId, String email, String passwordHash,
                           String tenantId, String roles, boolean enabled) {}

    boolean existsByEmail(String email);

    AuthUserDetails createUser(String email, String encodedPassword);

    Optional<AuthUserDetails> findByEmail(String email);

    Optional<AuthUserDetails> findById(String userId);
}
