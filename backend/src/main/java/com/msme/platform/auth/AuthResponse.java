package com.msme.platform.auth;

import com.msme.platform.user.UserRole;

public record AuthResponse(
        Long userId,
        String email,
        UserRole role,
        String token) {
}
