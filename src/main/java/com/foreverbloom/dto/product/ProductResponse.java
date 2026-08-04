package com.foreverbloom.dto.product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        BigDecimal discountPrice,
        Integer stockQuantity,
        String imageUrl,
        boolean featured,
        boolean active,
        Long categoryId,
        String categoryName,
        BigDecimal averageRating
) {
}
