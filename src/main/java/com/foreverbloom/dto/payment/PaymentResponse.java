package com.foreverbloom.dto.payment;

import com.foreverbloom.entity.enums.PaymentMethod;
import com.foreverbloom.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        BigDecimal amount,
        String transactionId,
        LocalDateTime paidAt
) {
}
