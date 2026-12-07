package com.classattendance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Password hashing (OD-4): every {@code AdminAccount.passwordHash} is a BCrypt hash, never plain text.
 *
 * <p>Spine-owned. Limb 1 (login) injects this {@link PasswordEncoder} to check a typed password
 * against the stored hash. It must not create its own encoder.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
