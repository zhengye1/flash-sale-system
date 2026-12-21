package io.github.zhengye1.flashsale.api;

import java.net.URI;

final class ProblemTypes {
    private static final String BASE = "https://zhengye1.github.io/flash-sale-system/problems/";
    static final URI MALFORMED_REQUEST = URI.create(BASE + "malformed-request");
    static final URI VALIDATION_ERROR = URI.create(BASE + "validation-error");

    private ProblemTypes() {}
}
