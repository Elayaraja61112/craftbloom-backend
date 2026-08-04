package com.foreverbloom.dto.coupon;

import com.foreverbloom.entity.enums.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponRequest(
        @NotBlank(message = "Coupon code is required")
        @Size(max = 50, message = "Coupon code must not exceed 50 characters")
        String code,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description,

        @NotNull(message = "Discount type is required")
        DiscountType discountType,

        @NotNull(message = "Discount value is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Discount value must be greater than zero")
        BigDecimal discountValue,

        @DecimalMin(value = "0.0", message = "Minimum order amount must not be negative")
        BigDecimal minimumOrderAmount,

        @DecimalMin(value = "0.0", message = "Maximum discount amount must not be negative")
        BigDecimal maxDiscountAmount,

        LocalDate startDate,

        LocalDate expiryDate,

        @jakarta.validation.constraints.Min(value = 1, message = "Usage limit must be at least 1")
        Integer usageLimit,

        boolean active
) {
}
