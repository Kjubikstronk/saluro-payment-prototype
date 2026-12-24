package com.saluro.config;

import com.saluro.model.User;
import com.saluro.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapConfig {

    private static final Logger log = LoggerFactory.getLogger(BootstrapConfig.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    /**
     * Creates the first admin from the environment. There is no default password:
     * without SALURO_ADMIN_PASSWORD no admin account is created.
     */
    @Bean
    CommandLineRunner seedAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder,
            AdminProperties properties) {
        return args -> {
            if (properties.password().isBlank()) {
                log.warn("SALURO_ADMIN_PASSWORD is not set, no admin account was created");
                return;
            }
            if (properties.password().length() < MIN_PASSWORD_LENGTH) {
                throw new IllegalStateException(
                        "SALURO_ADMIN_PASSWORD must have at least " + MIN_PASSWORD_LENGTH + " characters");
            }
            if (userRepository.existsByUsernameIgnoreCase(properties.username())) {
                return;
            }
            userRepository.save(
                    new User(properties.username(), passwordEncoder.encode(properties.password()), true));
            log.info("Created admin account '{}'", properties.username());
        };
    }
}
