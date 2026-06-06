package com.codexcrm.platform.common;

import java.time.Instant;
import java.util.List;

public record ApiError(
        Instant timestamp,
        String code,
        String message,
        List<String> details
) {
    public static ApiError of(String code, String message) {
        return new ApiError(Instant.now(), code, message, List.of());
    }

    public static ApiError of(String code, String message, List<String> details) {
        return new ApiError(Instant.now(), code, message, details);
    }
}
