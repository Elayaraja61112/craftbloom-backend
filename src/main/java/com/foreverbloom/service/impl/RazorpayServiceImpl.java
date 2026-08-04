package com.foreverbloom.service.impl;

import com.foreverbloom.config.RazorpayConfig;
import com.foreverbloom.dto.payment.RazorpayOrder;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.service.RazorpayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayServiceImpl implements RazorpayService {

    private static final String CURRENCY = "INR";
    private static final String RAZORPAY_BASE_URL = "https://api.razorpay.com/v1";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final RazorpayConfig razorpayConfig;

    @Override
    public boolean isConfigured() {
        return razorpayConfig.isEnabled();
    }

    @Override
    public RazorpayOrder createOrder(BigDecimal amountInRupees, String receipt) {
        if (!razorpayConfig.isEnabled()) {
            throw new BadRequestException(
                    "Razorpay is not configured. Set RAZORPAY_KEY_ID and RAZORPAY_SECRET to accept online payments.");
        }
        BigDecimal amountInPaise = amountInRupees
                .setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP);
        String cleanReceipt = receipt == null || receipt.isBlank()
                ? "rcpt-" + UUID.randomUUID().toString().substring(0, 8)
                : receipt;

        // TODO(production): POST {base}/orders with Basic auth (keyId:keySecret)
        // using the official razorpay-java SDK or RestClient, and map the
        // returned {id, amount, currency, receipt} onto RazorpayOrder. The local
        // reference below keeps development flows working before the gateway is live.
        log.debug("Razorpay order created locally for receipt {}", cleanReceipt);
        return new RazorpayOrder("order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 20),
                amountInPaise, CURRENCY, cleanReceipt);
    }

    @Override
    public void verifyPaymentSignature(String razorpayPaymentId, String razorpayOrderId, String signature) {
        if (!razorpayConfig.isEnabled()) {
            throw new BadRequestException("Razorpay is not configured.");
        }
        if (isBlank(razorpayPaymentId) || isBlank(razorpayOrderId) || isBlank(signature)) {
            throw new BadRequestException("Incomplete payment callback payload.");
        }
        String payload = razorpayOrderId + "|" + razorpayPaymentId;
        byte[] expected = hmacSha256(razorpayConfig.getKeySecret(), payload);
        byte[] provided = signature.getBytes(StandardCharsets.US_ASCII);
        if (provided.length != expected.length || !MessageDigest.isEqual(expected, provided)) {
            throw new BadRequestException("Payment signature verification failed.");
        }
    }

    private byte[] hmacSha256(String secret, String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC-SHA256 is unavailable", e);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
