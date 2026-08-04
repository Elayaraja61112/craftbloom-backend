package com.foreverbloom.service;

import com.foreverbloom.dto.order.OrderRequest;
import com.foreverbloom.dto.order.OrderResponse;
import com.foreverbloom.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;

public interface OrderService {

    OrderResponse placeOrder(OrderRequest request);

    Page<OrderResponse> getMyOrders(int page, int size);

    OrderResponse getMyOrderById(Long orderId);

    OrderResponse cancelOrder(Long orderId);

    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
}
