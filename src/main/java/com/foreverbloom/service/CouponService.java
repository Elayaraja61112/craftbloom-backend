package com.foreverbloom.service;

import com.foreverbloom.dto.coupon.CouponRequest;
import com.foreverbloom.dto.coupon.CouponResponse;
import com.foreverbloom.dto.coupon.CouponValidationResponse;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    List<CouponResponse> getActiveCoupons();

    CouponValidationResponse validateCoupon(String code, BigDecimal orderAmount);

    CouponResponse createCoupon(CouponRequest request);

    CouponResponse updateCoupon(Long couponId, CouponRequest request);

    void deleteCoupon(Long couponId);
}
