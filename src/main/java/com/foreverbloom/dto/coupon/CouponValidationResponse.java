package com.foreverbloom.dto.coupon;

import com.foreverbloom.entity.enums.DiscountType;

import java.math.BigDecimal;

public record CouponValidationResponse(
        boolean valid,
        String code,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        BigDecimal discountAmount,
        String message
) {
}
