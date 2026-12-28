package io.github.zhengye1.flashsale.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminSeederTests {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private static final String USERNAME = "test-admin-username";
    private static final String VALID_PASSWORD = "valid-seed-password";

    static Stream<String> invalidPasswords() {
        return Stream.of("short1", "CHANGEME", "changeme", "\u4e2d".repeat(25));
    }

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    private AdminSeeder seederWith(String username, String password) {
        AdminProperties properties = new AdminProperties(username, password);
        return new AdminSeeder(properties, validator, userRepository, passwordEncoder);
    }

    private AdminSeeder seederWith(String password) {
        return seederWith(USERNAME, password); // delegate, no duplication
    }

    @MethodSource("invalidPasswords")
    @ParameterizedTest
    void seedFailsWhenPasswordTooShort(String password) {

        assertThatThrownBy(() -> seederWith(password).seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("password") // the field name
                .hasMessageNotContaining(password); // must not leak the value

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void seedFailsWhenPasswordBlank(String password) {
        assertThatThrownBy(() -> seederWith(password).seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("password"); // the field name
        verify(userRepository, never()).save(any());
    }

    @Test
    void seedCreatesAdminWithEncodedPasswordWhenNoAdminExists() {
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(false);
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(passwordEncoder.encode(VALID_PASSWORD)).thenReturn("encoded-hash");

        seederWith(VALID_PASSWORD).seed();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo(USERNAME);
        assertThat(saved.getRole()).isEqualTo(Role.ADMIN);
        assertThat(saved.getPasswordHash()).isEqualTo("encoded-hash");
    }

    @Test
    void seedLowercasesUsernameBeforeCheckingAndSaving() {
        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(false);
        when(passwordEncoder.encode(VALID_PASSWORD)).thenReturn("encoded-hash");

        seederWith("Admin", VALID_PASSWORD).seed();
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("admin");
    }

    @Test
    void seedSkipsWhenAdminAlreadyExists() {
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(true);

        seederWith(VALID_PASSWORD).seed();

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void seedFailsWhenUsernameTakenByNonAdmin() {
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(false);
        when(userRepository.existsByUsername(USERNAME)).thenReturn(true);

        assertThatThrownBy(() -> seederWith(USERNAME, VALID_PASSWORD).seed())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("USERNAME"); // the field name
        verify(userRepository, never()).save(any());
    }
}
