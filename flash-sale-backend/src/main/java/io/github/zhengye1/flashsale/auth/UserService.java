package io.github.zhengye1.flashsale.auth;

import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse getByUsername(String username) {
        return UserResponse.from(userRepository
                .findByUsername(username)
                .orElseThrow(() -> new AuthenticatedUserNotFoundException(username)));
    }
}
