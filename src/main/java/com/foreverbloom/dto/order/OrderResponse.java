package com.foreverbloom.dto.order;

import com.foreverbloom.dto.address.AddressResponse;
import com.foreverbloom.dto.payment.PaymentResponse;
import com.foreverbloom.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal shippingAmount,
        BigDecimal totalAmount,
        String couponCode,
        LocalDateTime orderDate,
        LocalDate estimatedDeliveryDate,
        AddressResponse shippingAddress,
        PaymentResponse payment,
        List<OrderItemResponse> items
) {
}
