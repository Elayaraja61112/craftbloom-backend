package com.foreverbloom.dto.payment;

import jakarta.validation.constraints.NotBlank;

public record RazorpayVerificationRequest(
        @NotBlank(message = "razorpayPaymentId is required")
        String razorpayPaymentId,
        @NotBlank(message = "razorpayOrderId is required")
        String razorpayOrderId,
        @NotBlank(message = "signature is required")
        String signature
) {
}
