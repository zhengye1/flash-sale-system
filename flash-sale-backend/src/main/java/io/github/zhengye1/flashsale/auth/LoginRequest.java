package io.github.zhengye1.flashsale.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String username,
        @NotBlank @MaxUtf8Bytes(72) String password) {}
