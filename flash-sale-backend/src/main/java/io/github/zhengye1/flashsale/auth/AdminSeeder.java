package io.github.zhengye1.flashsale.auth;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;

class AdminSeeder {

    private final AdminProperties properties;
    private final Validator validator;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    AdminSeeder(
            AdminProperties properties,
            Validator validator,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.validator = validator;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    void seed() {
        Set<ConstraintViolation<AdminProperties>> violations = validator.validate(properties);
        if (!violations.isEmpty()) {
            String reasons = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage()) // field name + reason, never the value
                    .sorted()
                    .collect(Collectors.joining(", "));
            throw new IllegalStateException("Invalid admin seed configuration: " + reasons);
        }
    }
}
