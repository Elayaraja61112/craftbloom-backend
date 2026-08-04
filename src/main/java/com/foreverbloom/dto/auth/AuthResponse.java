package com.foreverbloom.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        String refreshToken,
        UserResponse user
) {
}
