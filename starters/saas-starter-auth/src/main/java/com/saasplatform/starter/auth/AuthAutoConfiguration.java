package com.saasplatform.starter.auth;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@AutoConfiguration
@EnableConfigurationProperties(AuthProperties.class)
@ConditionalOnProperty(prefix = "saas.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableJpaRepositories(basePackageClasses = SaasUserRepository.class)
@EntityScan(basePackageClasses = SaasUser.class)
@Import(SecurityConfig.class)
public class AuthAutoConfiguration {

    @Bean
    public JwtTokenProvider jwtTokenProvider(AuthProperties properties) {
        return new JwtTokenProvider(properties);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider tokenProvider) {
        return new JwtAuthenticationFilter(tokenProvider);
    }

    @Bean
    public AuthService authService(SaasUserRepository userRepository,
                                   org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
                                   JwtTokenProvider tokenProvider) {
        return new AuthService(userRepository, passwordEncoder, tokenProvider);
    }

    @Bean
    public AuthController authController(AuthService authService) {
        return new AuthController(authService);
    }
}
