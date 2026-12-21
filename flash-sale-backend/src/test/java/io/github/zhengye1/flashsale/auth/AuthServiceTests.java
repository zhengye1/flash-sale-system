package io.github.zhengye1.flashsale.auth;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.zhengye1.flashsale.security.TokenService;
import java.sql.SQLException;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {
    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    AuthService authService;

    @Mock
    TokenService tokenService;

    @BeforeEach
    void setup() {
        when(passwordEncoder.encode(anyString())).thenReturn("dummy-hash");
        this.authService = new AuthService(userRepository, passwordEncoder, tokenService);
    }

    @Test
    void registerThrowsUsernameAlreadyExistsWhenUniqueConstraintViolated() {
        when(userRepository.existsByUsername("test")).thenReturn(false);
        var cve = new ConstraintViolationException(
                "duplicate key", new SQLException("duplicate key"), "uk_users_username");
        var ex = new DataIntegrityViolationException("duplicate key", cve);
        when(userRepository.save(any(User.class))).thenThrow(ex);

        assertThatThrownBy(() -> authService.register("Test", "testPassw0rd"))
                .isInstanceOf(UsernameAlreadyExistsException.class);
    }

    @Test
    void registerRethrowsWhenCauseIsNotConstraintViolation() {
        when(userRepository.existsByUsername("test")).thenReturn(false);
        var ex = new DataIntegrityViolationException("Other data integrity violation");
        when(userRepository.save(any(User.class))).thenThrow(ex);

        assertThatThrownBy(() -> authService.register("Test", "testPassw0rd")).isSameAs(ex);
    }

    @Test
    void registerRethrowsWhenOtherConstraintViolated() {
        when(userRepository.existsByUsername("test")).thenReturn(false);
        var cve = new ConstraintViolationException(
                "other constraint", new SQLException("other constraint"), "some_other_constraint");
        var ex = new DataIntegrityViolationException("other constraint", cve);
        when(userRepository.save(any(User.class))).thenThrow(ex);
        assertThatThrownBy(() -> authService.register("Test", "testPassw0rd")).isSameAs(ex);
    }

    @Test
    void loginChecksPasswordAgainstDummyHashWhenUserNotFound() {
        when(userRepository.findByUsername("bob")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> authService.login("bob", "Passw0rd!")).isInstanceOf(InvalidCredentialsException.class);
        verify(passwordEncoder).matches("Passw0rd!", "dummy-hash");
    }
}
