package com.foreverbloom.dto.wishlist;

import java.math.BigDecimal;

public record WishlistResponse(
        Long id,
        Long productId,
        String productName,
        String imageUrl,
        BigDecimal price
) {
}
