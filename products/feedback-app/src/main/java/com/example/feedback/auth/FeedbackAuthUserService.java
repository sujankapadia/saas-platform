package com.example.feedback.auth;

import com.example.feedback.domain.AppUser;
import com.example.feedback.repository.AppUserRepository;
import com.saasplatform.starter.auth.AuthUserService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FeedbackAuthUserService implements AuthUserService {

    private final AppUserRepository userRepository;

    public FeedbackAuthUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public AuthUserDetails createUser(String email, String encodedPassword) {
        var user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(encodedPassword);
        user.setTenantId(UUID.randomUUID().toString());
        user.setRoles("USER");
        user.setEnabled(true);
        user = userRepository.save(user);
        return toDetails(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserDetails> findByEmail(String email) {
        return userRepository.findByEmail(email).map(this::toDetails);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserDetails> findById(String userId) {
        return userRepository.findById(UUID.fromString(userId)).map(this::toDetails);
    }

    private AuthUserDetails toDetails(AppUser user) {
        return new AuthUserDetails(
                user.getId().toString(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getTenantId(),
                user.getRoles(),
                user.isEnabled()
        );
    }
}
