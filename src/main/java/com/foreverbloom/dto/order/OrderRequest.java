package com.foreverbloom.dto.order;

import com.foreverbloom.entity.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OrderRequest(
        @NotNull(message = "Shipping address id is required")
        Long addressId,

        String couponCode,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @Valid
        @NotEmpty(message = "Order must contain at least one item")
        List<OrderItemRequest> items
) {
}
