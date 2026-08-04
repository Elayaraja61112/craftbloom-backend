package com.foreverbloom.dto.coupon;

import com.foreverbloom.entity.enums.DiscountType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponResponse(
        Long id,
        String code,
        String description,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal minimumOrderAmount,
        BigDecimal maxDiscountAmount,
        LocalDate expiryDate,
        boolean active
) {
}
