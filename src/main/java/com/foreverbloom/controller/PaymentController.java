package com.foreverbloom.controller;

import com.foreverbloom.dto.payment.PaymentResponse;
import com.foreverbloom.dto.payment.RazorpayVerificationRequest;
import com.foreverbloom.service.PaymentService;
import com.foreverbloom.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment endpoints (read + gateway-verified updates only)")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    @Operation(summary = "List the current user's payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments() {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getMyPayments()));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get the payment for one of the current user's orders")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentForOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentForOrder(orderId)));
    }

    @PostMapping("/order/{orderId}/verify")
    @Operation(summary = "Verify a Razorpay callback signature and mark the order paid")
    public ResponseEntity<ApiResponse<PaymentResponse>> verifyRazorpayPayment(
            @PathVariable Long orderId, @Valid @RequestBody RazorpayVerificationRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Payment verified",
                paymentService.verifyRazorpayPayment(orderId,
                        request.razorpayPaymentId(), request.razorpayOrderId(), request.signature())));
    }
}
