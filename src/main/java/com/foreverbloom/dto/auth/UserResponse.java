package com.foreverbloom.dto.auth;

import java.util.List;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        boolean enabled,
        List<String> roles
) {
}
