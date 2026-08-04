package com.foreverbloom.controller;

import com.foreverbloom.dto.coupon.CouponResponse;
import com.foreverbloom.dto.coupon.CouponValidationResponse;
import com.foreverbloom.service.CouponService;
import com.foreverbloom.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Public coupon endpoints")
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    @Operation(summary = "List all active coupons")
    public ResponseEntity<ApiResponse<List<CouponResponse>>> getActiveCoupons() {
        return ResponseEntity.ok(ApiResponse.success(couponService.getActiveCoupons()));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate a coupon code against an order amount")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validateCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal orderAmount) {
        return ResponseEntity.ok(ApiResponse.success(couponService.validateCoupon(code, orderAmount)));
    }
}
