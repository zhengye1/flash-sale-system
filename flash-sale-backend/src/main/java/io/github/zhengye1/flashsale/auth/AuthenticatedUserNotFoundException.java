package io.github.zhengye1.flashsale.auth;

public class AuthenticatedUserNotFoundException extends RuntimeException {
    public AuthenticatedUserNotFoundException(String username) {
        super("Authenticated user not found: " + username);
    }
}
