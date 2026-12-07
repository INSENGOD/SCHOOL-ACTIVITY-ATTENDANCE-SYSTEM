package com.classattendance.service;

import com.classattendance.model.AdminAccount;

import java.util.Optional;

/** Authentication for the single president (OD-2). Used by Limb 1 (login). */
public interface AuthService {

    /**
     * Checks a login attempt.
     *
     * @return the account if the username exists, the account is active and the password matches the BCrypt
     *         hash; otherwise empty. The reason is deliberately not revealed (one generic failure).
     */
    Optional<AdminAccount> authenticate(String username, String rawPassword);

    /**
     * Creates the president account, hashing the password with BCrypt (OD-4).
     *
     * @throws IllegalStateException if a president already exists (OD-2: exactly one row)
     * @throws IllegalArgumentException if the username or password is blank
     */
    AdminAccount createPresident(String username, String rawPassword);
}
