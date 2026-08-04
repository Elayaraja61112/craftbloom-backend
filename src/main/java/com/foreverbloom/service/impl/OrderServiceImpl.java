package com.foreverbloom.service.impl;

import com.foreverbloom.dto.order.OrderItemRequest;
import com.foreverbloom.dto.order.OrderRequest;
import com.foreverbloom.dto.order.OrderResponse;
import com.foreverbloom.entity.Address;
import com.foreverbloom.entity.Coupon;
import com.foreverbloom.entity.Order;
import com.foreverbloom.entity.OrderItem;
import com.foreverbloom.entity.Payment;
import com.foreverbloom.entity.Product;
import com.foreverbloom.entity.User;
import com.foreverbloom.entity.enums.DiscountType;
import com.foreverbloom.entity.enums.OrderStatus;
import com.foreverbloom.entity.enums.PaymentMethod;
import com.foreverbloom.entity.enums.PaymentStatus;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.AddressRepository;
import com.foreverbloom.repository.CouponRepository;
import com.foreverbloom.repository.OrderRepository;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.EmailService;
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
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("999.00");
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("49.00");
    private static final int ESTIMATED_DELIVERY_DAYS = 5;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String ORDER_NUMBER_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final SecurityUtils securityUtils;
    private final EmailService emailService;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        User user = securityUtils.getCurrentUser();

        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.addressId()));

        List<OrderItem> items = buildOrderItems(request.items());
        BigDecimal subtotal = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = applyCoupon(request.couponCode(), subtotal);
        BigDecimal shipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : STANDARD_SHIPPING;
        BigDecimal total = subtotal.subtract(discount).add(shipping);

        LocalDateTime orderDate = LocalDateTime.now();
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .shippingAddress(address)
                .status(OrderStatus.PENDING)
                .subtotal(subtotal)
                .discountAmount(discount)
                .shippingAmount(shipping)
                .totalAmount(total)
                .orderDate(orderDate)
                .estimatedDeliveryDate(orderDate.toLocalDate().plusDays(ESTIMATED_DELIVERY_DAYS))
                .build();

        items.forEach(item -> item.setOrder(order));
        order.setItems(items);

        if (request.couponCode() != null && !request.couponCode().isBlank()) {
            couponRepository.findByCode(request.couponCode()).ifPresent(coupon -> {
                order.setCoupon(coupon);
                couponRepository.incrementUsedCount(coupon.getId());
            });
        }

        orderRepository.save(order);

        Payment payment = Payment.builder()
                .order(order)
                .user(user)
                .paymentMethod(request.paymentMethod())
                .amount(total)
                .status(PaymentStatus.PENDING)
                .transactionId(generateTransactionId(request.paymentMethod(), order.getOrderNumber()))
                .build();
        order.setPayment(payment);
        orderRepository.save(order);

        emailService.sendOrderConfirmationEmail(order);

        return dtoMapper.toOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "orderDate"));
        return orderRepository.findByUserId(securityUtils.getCurrentUserId(), pageable)
                .map(dtoMapper::toOrderResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getMyOrderById(Long orderId) {
        Order order = getOwnedOrder(orderId);
        return dtoMapper.toOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = getOwnedOrder(orderId);
        OrderStatus status = order.getStatus();
        if (status == OrderStatus.SHIPPED || status == OrderStatus.OUT_FOR_DELIVERY
                || status == OrderStatus.DELIVERED) {
            throw new BadRequestException("Order cannot be cancelled once it has been shipped");
        }
        order.setStatus(OrderStatus.CANCELLED);
        restoreStock(order);
        return dtoMapper.toOrderResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException("Cannot change status of a " + order.getStatus().name().toLowerCase() + " order");
        }
        order.setStatus(status);
        if (status == OrderStatus.DELIVERED && order.getPayment() != null
                && order.getPayment().getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY
                && order.getPayment().getStatus() == PaymentStatus.PENDING) {
            order.getPayment().setStatus(PaymentStatus.SUCCESS);
            order.getPayment().setPaidAt(LocalDateTime.now());
        }
        OrderResponse response = dtoMapper.toOrderResponse(orderRepository.save(order));
        if (status == OrderStatus.DELIVERED) {
            emailService.sendOrderDeliveredEmail(order);
        }
        return response;
    }

    private Order getOwnedOrder(Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
    }

    private List<OrderItem> buildOrderItems(List<OrderItemRequest> requests) {
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemRequest request : requests) {
            Product product = productRepository.findById(request.productId())
                    .filter(Product::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.productId()));
            if (request.quantity() > product.getStockQuantity()) {
                throw new BadRequestException("Insufficient stock for product '" + product.getName()
                        + "'. Available: " + product.getStockQuantity());
            }
            BigDecimal unitPrice = product.getDiscountPrice() != null
                    ? product.getDiscountPrice() : product.getPrice();
            product.setStockQuantity(product.getStockQuantity() - request.quantity());
            items.add(OrderItem.builder()
                    .product(product)
                    .quantity(request.quantity())
                    .unitPrice(unitPrice)
                    .subtotal(unitPrice.multiply(BigDecimal.valueOf(request.quantity())))
                    .build());
        }
        return items;
    }

    private BigDecimal applyCoupon(String code, BigDecimal subtotal) {
        if (code == null || code.isBlank()) {
            return BigDecimal.ZERO;
        }
        Coupon coupon = couponRepository.findByCode(code)
                .orElseThrow(() -> new BadRequestException("Invalid coupon code: " + code));
        if (!coupon.isActive()) {
            throw new BadRequestException("Coupon '" + code + "' is not active");
        }
        if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Coupon '" + code + "' has expired");
        }
        if (coupon.getStartDate() != null && coupon.getStartDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Coupon '" + code + "' is not yet valid");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon '" + code + "' has reached its usage limit");
        }
        if (coupon.getMinimumOrderAmount() != null
                && subtotal.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            throw new BadRequestException("Order subtotal does not meet the minimum for coupon '" + code + "'");
        }
        BigDecimal discount = coupon.getDiscountType() == DiscountType.PERCENTAGE
                ? subtotal.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : coupon.getDiscountValue();
        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return discount;
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
    }

    private String generateOrderNumber() {
        String base = "FB-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String number;
        do {
            number = base + randomOrderNumberSuffix();
        } while (orderRepository.existsByOrderNumber(number));
        return number;
    }

    private String randomOrderNumberSuffix() {
        SecureRandom random = new SecureRandom();
        StringBuilder suffix = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            suffix.append(ORDER_NUMBER_ALPHABET.charAt(random.nextInt(ORDER_NUMBER_ALPHABET.length())));
        }
        return suffix.toString();
    }

    private String generateTransactionId(PaymentMethod method, String orderNumber) {
        if (method == PaymentMethod.CASH_ON_DELIVERY) {
            return null;
        }
        return method.name() + "-PLACEHOLDER-" + orderNumber + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
