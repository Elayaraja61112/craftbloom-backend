package com.foreverbloom.dto.review;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long productId,
        String productName,
        Long userId,
        String userName,
        Integer rating,
        String title,
        String comment,
        LocalDateTime createdAt
) {
}
