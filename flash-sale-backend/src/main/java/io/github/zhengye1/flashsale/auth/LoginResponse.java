package io.github.zhengye1.flashsale.auth;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {
    private static final String BEARER = "Bearer";

    public static LoginResponse bearer(String accessToken, long expiresIn) {
        return new LoginResponse(accessToken, BEARER, expiresIn);
    }
}
