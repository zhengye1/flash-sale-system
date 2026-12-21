package io.github.zhengye1.flashsale.auth;

import io.github.zhengye1.flashsale.security.TokenService;
import java.util.Locale;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final TokenService tokenService;
    private final String dummyHash;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyHash = passwordEncoder.encode("dummyPassw0rd!");
    }

    public UserResponse register(String username, String password) {
        String normalized = username.toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(normalized)) {
            throw new UsernameAlreadyExistsException(normalized);
        }
        try {
            User saved = userRepository.save(new User(normalized, this.passwordEncoder.encode(password), Role.USER));
            return UserResponse.from(saved);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException cve
                    && "uk_users_username".equals(cve.getConstraintName())) {
                throw new UsernameAlreadyExistsException(normalized);
            }
            throw e;
        }
    }

    public LoginResponse login(String username, String password) {
        String normalized = username.toLowerCase(Locale.ROOT);
        User user = userRepository.findByUsername(normalized).orElse(null);
        if (user == null) {
            passwordEncoder.matches(password, dummyHash);
            throw new InvalidCredentialsException();
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        String token = tokenService.issue(normalized, user.getRole().name());
        return LoginResponse.bearer(token, tokenService.expiresInSeconds());
    }
}
