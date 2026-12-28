package io.github.zhengye1.flashsale.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "flashsale.admin")
record AdminProperties(
        @NotBlank String username,

        @NotBlank
        @Size(min = 8)
        @MaxUtf8Bytes(72)
        @Pattern(
                regexp = "^(?!CHANGEME$).*",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "must not be the default placeholder")
        String password) {}
