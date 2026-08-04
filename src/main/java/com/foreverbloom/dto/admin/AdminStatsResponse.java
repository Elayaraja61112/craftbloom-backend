package com.foreverbloom.dto.admin;

import com.foreverbloom.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.util.Map;

public record AdminStatsResponse(
        long totalUsers,
        long totalProducts,
        long totalOrders,
        BigDecimal totalRevenue,
        long pendingOrders,
        Map<OrderStatus, Long> ordersPerStatus
) {
}
