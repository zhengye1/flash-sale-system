package io.github.zhengye1.flashsale.auth;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminSeederTests {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    static Stream<String> invalidPasswords() {
        return Stream.of("short1", "CHANGEME", "changeme", "\u4e2d".repeat(25));
    }

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    private AdminSeeder seederWith(String password) {
        AdminProperties properties = new AdminProperties("test-admin-username", password);
        return new AdminSeeder(properties, VALIDATOR, userRepository, passwordEncoder);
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
}
