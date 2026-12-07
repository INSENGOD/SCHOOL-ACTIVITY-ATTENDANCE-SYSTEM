package com.classattendance.service.stub;

import com.classattendance.model.AdminRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthServiceStubTest {

    private AuthServiceStub service;

    @BeforeEach
    void setUp() {
        service = new AuthServiceStub(new BCryptPasswordEncoder());
    }

    @Test
    void the_placeholder_president_can_log_in() {
        var account = service.authenticate(AuthServiceStub.PLACEHOLDER_USERNAME, AuthServiceStub.PLACEHOLDER_PASSWORD);

        assertThat(account).isPresent();
        assertThat(account.get().getRole()).isEqualTo(AdminRole.PRESIDENT);
        assertThat(account.get().isActive()).isTrue();
    }

    @Test
    void a_wrong_password_is_rejected() {
        assertThat(service.authenticate(AuthServiceStub.PLACEHOLDER_USERNAME, "wrong")).isEmpty();
    }

    @Test
    void an_unknown_username_is_rejected() {
        assertThat(service.authenticate("nobody", AuthServiceStub.PLACEHOLDER_PASSWORD)).isEmpty();
    }

    @Test
    void null_credentials_are_rejected() {
        assertThat(service.authenticate(null, null)).isEmpty();
    }

    @Test
    void the_password_is_stored_as_a_bcrypt_hash_never_as_plain_text() {
        var hash = service.authenticate(AuthServiceStub.PLACEHOLDER_USERNAME, AuthServiceStub.PLACEHOLDER_PASSWORD)
                .orElseThrow().getPasswordHash();

        assertThat(hash).startsWith("$2");
        assertThat(hash).doesNotContain(AuthServiceStub.PLACEHOLDER_PASSWORD);
    }

    @Test
    void a_second_president_is_rejected() {
        assertThatThrownBy(() -> service.createPresident("other", "another-password"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void a_blank_username_or_password_is_rejected() {
        var empty = new AuthServiceStub(new BCryptPasswordEncoder());
        assertThatThrownBy(() -> empty.createPresident(" ", "x")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> empty.createPresident("x", "")).isInstanceOf(IllegalArgumentException.class);
    }
}
