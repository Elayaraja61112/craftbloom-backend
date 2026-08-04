package com.foreverbloom.service.impl;

import com.foreverbloom.dto.coupon.CouponRequest;
import com.foreverbloom.dto.coupon.CouponResponse;
import com.foreverbloom.dto.coupon.CouponValidationResponse;
import com.foreverbloom.entity.Coupon;
import com.foreverbloom.entity.enums.DiscountType;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.DuplicateResourceException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.CouponRepository;
import com.foreverbloom.service.CouponService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getActiveCoupons() {
        LocalDate today = LocalDate.now();
        return couponRepository.findByActiveTrue().stream()
                .filter(coupon -> coupon.getExpiryDate() == null || !coupon.getExpiryDate().isBefore(today))
                .map(dtoMapper::toCouponResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(String code, BigDecimal orderAmount) {
        Coupon coupon = couponRepository.findByCode(code).orElse(null);
        if (coupon == null) {
            return invalid(code, "Invalid coupon code");
        }
        if (!coupon.isActive()) {
            return invalid(code, "This coupon is not active");
        }
        if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDate.now())) {
            return invalid(code, "This coupon has expired");
        }
        if (coupon.getStartDate() != null && coupon.getStartDate().isAfter(LocalDate.now())) {
            return invalid(code, "This coupon is not yet valid");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            return invalid(code, "This coupon has reached its usage limit");
        }
        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return invalid(code, "A positive order amount is required");
        }
        if (coupon.getMinimumOrderAmount() != null
                && orderAmount.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            return invalid(code, "Order amount does not meet the minimum for this coupon");
        }

        BigDecimal discountAmount = computeDiscount(coupon, orderAmount);
        return new CouponValidationResponse(true, code, coupon.getDiscountType(), coupon.getDiscountValue(),
                coupon.getMaxDiscountAmount(), discountAmount, "Coupon is valid");
    }

    private BigDecimal computeDiscount(Coupon coupon, BigDecimal orderAmount) {
        BigDecimal discount = coupon.getDiscountType() == DiscountType.PERCENTAGE
                ? orderAmount.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : coupon.getDiscountValue();
        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }
        return discount;
    }

    private CouponValidationResponse invalid(String code, String message) {
        return new CouponValidationResponse(false, code, null, null, null, BigDecimal.ZERO, message);
    }

    @Override
    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {
        if (couponRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Coupon code already exists: " + request.code());
        }
        if (request.expiryDate() != null && request.expiryDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Expiry date must be in the future");
        }
        Coupon coupon = Coupon.builder()
                .code(request.code())
                .description(request.description())
                .discountType(request.discountType())
                .discountValue(request.discountValue())
                .minimumOrderAmount(request.minimumOrderAmount())
                .maxDiscountAmount(request.maxDiscountAmount())
                .startDate(request.startDate())
                .expiryDate(request.expiryDate())
                .usageLimit(request.usageLimit())
                .active(request.active())
                .build();
        return dtoMapper.toCouponResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public CouponResponse updateCoupon(Long couponId, CouponRequest request) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", couponId));
        if (!coupon.getCode().equals(request.code()) && couponRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Coupon code already exists: " + request.code());
        }
        coupon.setCode(request.code());
        coupon.setDescription(request.description());
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue());
        coupon.setMinimumOrderAmount(request.minimumOrderAmount());
        coupon.setMaxDiscountAmount(request.maxDiscountAmount());
        coupon.setStartDate(request.startDate());
        coupon.setExpiryDate(request.expiryDate());
        coupon.setUsageLimit(request.usageLimit());
        coupon.setActive(request.active());
        return dtoMapper.toCouponResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public void deleteCoupon(Long couponId) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", couponId));
        coupon.setActive(false);
    }
}
