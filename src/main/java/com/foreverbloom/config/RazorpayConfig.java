package com.foreverbloom.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Runtime representation of the Razorpay credentials.
 *
 * Values are injected from {@code razorpay.key-id} / {@code razorpay.key-secret},
 * which in turn read the {@code RAZORPAY_KEY_ID} and {@code RAZORPAY_SECRET}
 * environment variables (see .env.example). When either key is missing the
 * gateway is treated as unconfigured and order creation fails closed.
 */
@Getter
@Component
public class RazorpayConfig {

    private final String keyId;
    private final String keySecret;
    private final boolean enabled;

    public RazorpayConfig(
            @Value("${razorpay.key-id:}") String keyId,
            @Value("${razorpay.key-secret:}") String keySecret) {
        this.keyId = keyId == null ? "" : keyId.trim();
        this.keySecret = keySecret == null ? "" : keySecret.trim();
        this.enabled = !this.keyId.isEmpty() && !this.keySecret.isEmpty();
    }
}
