package com.foreverbloom.dto.admin;

import java.math.BigDecimal;

public record RevenueResponse(
        BigDecimal totalRevenue,
        long deliveredOrders,
        BigDecimal averageOrderValue
) {
}
