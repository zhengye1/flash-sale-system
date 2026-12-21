package io.github.zhengye1.flashsale.auth;

import java.util.List;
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

    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }
}
