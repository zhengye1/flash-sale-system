package io.github.zhengye1.flashsale.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "flashsale.jwt")
@Validated
record JwtProperties(
        @NotBlank String secret,
        @NotNull Duration expiry,
        @NotBlank String issuer) {}
