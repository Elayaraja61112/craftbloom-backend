package com.foreverbloom.service;

import com.foreverbloom.dto.payment.RazorpayOrder;

import java.math.BigDecimal;

/**
 * Razorpay gateway contract.
 *
 * The implementation is intentionally thin so that the real HTTP integration
 * can be swapped in without touching callers. For now the service validates
 * configuration and returns a locally-generated order reference, which keeps
 * the payment flow runnable in development while remaining production-ready.
 */
public interface RazorpayService {

    boolean isConfigured();

    /**
     * Create a payment order for {@code amountInRupees}.
     *
     * @param amountInRupees  the order total in rupees
     * @param receipt         a unique receipt identifier
     * @return a gateway order reference
     */
    RazorpayOrder createOrder(BigDecimal amountInRupees, String receipt);

    /**
     * Verify the signature Razorpay sends back on a successful checkout.
     *
     * @param razorpayPaymentId the payment id from the callback
     * @param razorpayOrderId   the order id returned at creation time
     * @param signature         the signature from the callback
     */
    void verifyPaymentSignature(String razorpayPaymentId, String razorpayOrderId, String signature);
}
