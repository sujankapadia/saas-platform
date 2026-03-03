package com.saasplatform.starter.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaasUserRepository extends JpaRepository<SaasUser, UUID> {

    Optional<SaasUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
