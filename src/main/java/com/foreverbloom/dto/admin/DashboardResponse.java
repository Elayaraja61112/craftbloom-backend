package com.foreverbloom.dto.admin;

import java.math.BigDecimal;

public record DashboardResponse(
        long totalUsers,
        long totalOrders,
        long totalProducts,
        BigDecimal revenue,
        long pendingOrders,
        long deliveredOrders,
        long lowStockProducts
) {
}
