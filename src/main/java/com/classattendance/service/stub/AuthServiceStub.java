package com.classattendance.service.stub;

import com.classattendance.model.AdminAccount;
import com.classattendance.model.AdminRole;
import com.classattendance.service.AuthService;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * In-memory {@link AuthService}. Active unless the {@code db} profile is on.
 *
 * <p>Seeds a PLACEHOLDER president for development only (OD-4). These credentials are FAKE and PUBLIC. The
 * placeholder must never exist in a real deployment or a real database: remove or replace it first.
 */
@Service
@Profile("!db")
public class AuthServiceStub implements AuthService {

    /** FAKE development credentials (public on purpose). */
    public static final String PLACEHOLDER_USERNAME = "president";
    public static final String PLACEHOLDER_PASSWORD = "placeholder-password";

    private final PasswordEncoder passwordEncoder;
    private AdminAccount president;

    public AuthServiceStub(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        create(PLACEHOLDER_USERNAME, PLACEHOLDER_PASSWORD);
    }

    @Override
    public synchronized Optional<AdminAccount> authenticate(String username, String rawPassword) {
        if (president == null || username == null || rawPassword == null) {
            return Optional.empty();
        }
        boolean matches = president.isActive()
                && president.getUsername().equals(username)
                && passwordEncoder.matches(rawPassword, president.getPasswordHash());
        return matches ? Optional.of(president) : Optional.empty();
    }

    @Override
    public synchronized AdminAccount createPresident(String username, String rawPassword) {
        return create(username, rawPassword);
    }

    private AdminAccount create(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Username and password must not be blank");
        }
        if (president != null) {
            throw new IllegalStateException("A president account already exists (OD-2: exactly one)");
        }
        president = new AdminAccount(1L, username, passwordEncoder.encode(rawPassword), AdminRole.PRESIDENT, true);
        return president;
    }
}
