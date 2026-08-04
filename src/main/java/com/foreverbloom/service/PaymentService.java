package com.foreverbloom.service;

import com.foreverbloom.dto.payment.PaymentResponse;

import java.util.List;

public interface PaymentService {

    List<PaymentResponse> getMyPayments();

    PaymentResponse getPaymentForOrder(Long orderId);

    /**
     * Verify a Razorpay checkout signature against the gateway secret and, on
     * success, mark the current user's order payment as paid. The client can
     * never set a payment status directly; it can only submit the gateway
     * callback values which are re-verified server-side.
     */
    PaymentResponse verifyRazorpayPayment(Long orderId, String razorpayPaymentId,
                                          String razorpayOrderId, String signature);
}
