package com.msme.platform.common.api;

import java.time.OffsetDateTime;

public record ApiResponse<T>(
        OffsetDateTime timestamp,
        String message,
        T data) {

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(OffsetDateTime.now(), message, data);
    }
}
