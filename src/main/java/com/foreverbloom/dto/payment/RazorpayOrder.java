package com.foreverbloom.dto.payment;

import java.math.BigDecimal;

/**
 * A payment order reference returned by the Razorpay gateway.
 *
 * In production this maps 1:1 onto the {@code id}, {@code amount},
 * {@code currency} and {@code receipt} fields of a Razorpay order object.
 */
public record RazorpayOrder(
        String id,
        BigDecimal amountInPaise,
        String currency,
        String receipt
) {
}
