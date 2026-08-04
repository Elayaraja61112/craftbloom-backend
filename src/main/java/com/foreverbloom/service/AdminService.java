package com.foreverbloom.service;

import com.foreverbloom.dto.admin.AdminStatsResponse;
import com.foreverbloom.dto.admin.DashboardResponse;
import com.foreverbloom.dto.admin.RevenueResponse;
import com.foreverbloom.dto.auth.UserResponse;
import com.foreverbloom.dto.order.OrderResponse;
import com.foreverbloom.dto.product.ProductResponse;
import com.foreverbloom.dto.review.ReviewResponse;
import com.foreverbloom.entity.enums.OrderStatus;
import com.foreverbloom.entity.enums.RoleName;
import org.springframework.data.domain.Page;

public interface AdminService {

    AdminStatsResponse getStats();

    DashboardResponse getDashboard();

    RevenueResponse getRevenue();

    Page<UserResponse> getAllUsers(int page, int size);

    UserResponse getUserById(Long userId);

    UserResponse updateUserRole(Long userId, RoleName roleName);

    UserResponse setUserEnabled(Long userId, boolean enabled);

    Page<OrderResponse> getAllOrders(int page, int size);

    OrderResponse getOrderById(Long orderId);

    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);

    Page<ProductResponse> getAllProducts(int page, int size);

    Page<ReviewResponse> getAllReviews(int page, int size);

    void deleteReview(Long reviewId);
}
