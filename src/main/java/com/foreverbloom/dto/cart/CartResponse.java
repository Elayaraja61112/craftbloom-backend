package com.foreverbloom.dto.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long id,
        Long userId,
        int itemCount,
        BigDecimal totalAmount,
        List<CartItemResponse> items
) {
}
