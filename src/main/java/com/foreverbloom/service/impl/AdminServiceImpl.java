package com.foreverbloom.service.impl;

import com.foreverbloom.dto.admin.AdminStatsResponse;
import com.foreverbloom.dto.admin.DashboardResponse;
import com.foreverbloom.dto.admin.RevenueResponse;
import com.foreverbloom.dto.auth.UserResponse;
import com.foreverbloom.dto.order.OrderResponse;
import com.foreverbloom.dto.product.ProductResponse;
import com.foreverbloom.dto.review.ReviewResponse;
import com.foreverbloom.entity.Role;
import com.foreverbloom.entity.Review;
import com.foreverbloom.entity.User;
import com.foreverbloom.entity.enums.OrderStatus;
import com.foreverbloom.entity.enums.RoleName;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.OrderRepository;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.repository.ReviewRepository;
import com.foreverbloom.repository.RoleRepository;
import com.foreverbloom.repository.UserRepository;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.AdminService;
import com.foreverbloom.service.OrderService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final List<OrderStatus> PENDING_STATUSES =
            List.of(OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.PREPARING, OrderStatus.PACKED);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final RoleRepository roleRepository;
    private final OrderService orderService;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        Map<OrderStatus, Long> ordersPerStatus = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            ordersPerStatus.put(status, orderRepository.countByStatus(status));
        }
        return new AdminStatsResponse(
                userRepository.count(),
                productRepository.count(),
                orderRepository.count(),
                totalRevenue(),
                orderRepository.countByStatusIn(PENDING_STATUSES),
                ordersPerStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        return new DashboardResponse(
                userRepository.count(),
                orderRepository.count(),
                productRepository.count(),
                totalRevenue(),
                orderRepository.countByStatusIn(PENDING_STATUSES),
                orderRepository.countByStatus(OrderStatus.DELIVERED),
                productRepository.countByStockQuantityLessThan(LOW_STOCK_THRESHOLD));
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueResponse getRevenue() {
        long delivered = orderRepository.countByStatus(OrderStatus.DELIVERED);
        BigDecimal revenue = totalRevenue();
        BigDecimal average = delivered > 0
                ? revenue.divide(BigDecimal.valueOf(delivered), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return new RevenueResponse(revenue, delivered, average);
    }

    private BigDecimal totalRevenue() {
        return orderRepository.sumTotalAmountByStatus(OrderStatus.DELIVERED);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(int page, int size) {
        return userRepository.findAll(descendingPageable(page, size, "createdAt"))
                .map(dtoMapper::toUserResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        return dtoMapper.toUserResponse(getUser(userId));
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long userId, RoleName roleName) {
        User user = getUser(userId);
        if (user.getId().equals(securityUtils.getCurrentUserId()) && roleName != RoleName.ROLE_ADMIN) {
            throw new BadRequestException("You cannot demote your own account");
        }
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
        user.setRoles(Set.of(role));
        return dtoMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse setUserEnabled(Long userId, boolean enabled) {
        User user = getUser(userId);
        if (user.getId().equals(securityUtils.getCurrentUserId()) && !enabled) {
            throw new BadRequestException("You cannot disable your own account");
        }
        user.setEnabled(enabled);
        return dtoMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(int page, int size) {
        return orderRepository.findAll(descendingPageable(page, size, "orderDate"))
                .map(dtoMapper::toOrderResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        return dtoMapper.toOrderResponse(orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId)));
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        return orderService.updateOrderStatus(orderId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(int page, int size) {
        return dtoMapper.toProductResponsePage(
                productRepository.findAll(descendingPageable(page, size, "createdAt")));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getAllReviews(int page, int size) {
        return reviewRepository.findAll(descendingPageable(page, size, "createdAt"))
                .map(dtoMapper::toReviewResponse);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
        reviewRepository.delete(review);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private Pageable descendingPageable(int page, int size, String sortBy) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, sortBy));
    }
}
