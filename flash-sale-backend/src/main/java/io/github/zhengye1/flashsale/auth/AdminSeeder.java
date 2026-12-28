package io.github.zhengye1.flashsale.auth;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;

class AdminSeeder {
    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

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

        String username = properties.username().toLowerCase(Locale.ROOT);
        if (userRepository.existsByRole(Role.ADMIN)) {
            log.info("Admin user already exists, skipping seed; ADMIN_USERNAME and ADMIN_PASSWORD are ignored");
            return;
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException(String.format(
                    "Cannot seed admin: username '%s' is already taken by a non-admin user. Set ADMIN_USERNAME to a"
                            + " different value.",
                    username));
        }
        String passwordHash = passwordEncoder.encode(properties.password());

        User user = new User(username, passwordHash, Role.ADMIN);
        userRepository.save(user);
        log.info("Seeded admin user '{}'", username);
    }
}
