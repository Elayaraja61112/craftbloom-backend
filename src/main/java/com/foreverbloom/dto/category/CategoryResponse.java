package com.foreverbloom.dto.category;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        String imageUrl,
        boolean active
) {
}
