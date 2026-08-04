package com.foreverbloom.dto.review;

import java.math.BigDecimal;

public record ProductRatingResponse(
        Long productId,
        BigDecimal averageRating,
        long reviewCount
) {
}
