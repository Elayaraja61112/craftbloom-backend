package com.foreverbloom.util;

import com.foreverbloom.dto.address.AddressResponse;
import com.foreverbloom.dto.auth.UserResponse;
import com.foreverbloom.dto.cart.CartItemResponse;
import com.foreverbloom.dto.cart.CartResponse;
import com.foreverbloom.dto.category.CategoryResponse;
import com.foreverbloom.dto.contact.ContactMessageResponse;
import com.foreverbloom.dto.coupon.CouponResponse;
import com.foreverbloom.dto.order.OrderItemResponse;
import com.foreverbloom.dto.order.OrderResponse;
import com.foreverbloom.dto.payment.PaymentResponse;
import com.foreverbloom.dto.product.ProductResponse;
import com.foreverbloom.dto.review.ReviewResponse;
import com.foreverbloom.dto.wishlist.WishlistResponse;
import com.foreverbloom.entity.Address;
import com.foreverbloom.entity.Cart;
import com.foreverbloom.entity.CartItem;
import com.foreverbloom.entity.Category;
import com.foreverbloom.entity.ContactMessage;
import com.foreverbloom.entity.Coupon;
import com.foreverbloom.entity.Order;
import com.foreverbloom.entity.OrderItem;
import com.foreverbloom.entity.Payment;
import com.foreverbloom.entity.Product;
import com.foreverbloom.entity.Review;
import com.foreverbloom.entity.User;
import com.foreverbloom.entity.Wishlist;
import com.foreverbloom.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DtoMapper {

    private final ReviewRepository reviewRepository;

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.isEnabled(),
                user.getRoles().stream().map(role -> role.getName().name()).toList());
    }

    public CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getImageUrl(),
                category.isActive());
    }

    public ContactMessageResponse toContactMessageResponse(ContactMessage message) {
        return new ContactMessageResponse(
                message.getId(),
                message.getName(),
                message.getEmail(),
                message.getPhone(),
                message.getSubject(),
                message.getBody(),
                message.isRead(),
                message.isReplied(),
                message.isArchived(),
                message.getReplyText(),
                message.getRepliedAt(),
                message.getCreatedAt());
    }

    public ProductResponse toProductResponse(Product product) {
        Double averageRating = reviewRepository.findAverageRatingByProduct(product);
        return toProductResponse(product, averageRating);
    }

    /**
     * Renders a product using pre-fetched average ratings (keyed by product id)
     * so that list rendering never triggers a per-product rating query.
     */
    public ProductResponse toProductResponse(Product product, Map<Long, Double> averageRatings) {
        Double averageRating = averageRatings != null ? averageRatings.get(product.getId()) : null;
        return toProductResponse(product, averageRating);
    }

    private ProductResponse toProductResponse(Product product, Double averageRating) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getDiscountPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.isFeatured(),
                product.isActive(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                averageRating != null ? BigDecimal.valueOf(averageRating) : null);
    }

    /** Maps a whole page using a single batched rating query instead of N queries. */
    public Page<ProductResponse> toProductResponsePage(Page<Product> page) {
        Map<Long, Double> ratings = averageRatingsFor(page.getContent());
        return page.map(product -> toProductResponse(product, ratings));
    }

    /** Maps a whole list using a single batched rating query instead of N queries. */
    public List<ProductResponse> toProductResponseList(List<Product> products) {
        Map<Long, Double> ratings = averageRatingsFor(products);
        return products.stream()
                .map(product -> toProductResponse(product, ratings))
                .toList();
    }

    private Map<Long, Double> averageRatingsFor(List<Product> products) {
        List<Long> productIds = products.stream().map(Product::getId).toList();
        if (productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return reviewRepository.findAverageRatingsByProductIds(productIds).stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> row[1] == null ? null : ((Number) row[1]).doubleValue()));
    }

    public AddressResponse toAddressResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getPhone(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.isDefaultAddress());
    }

    public CartItemResponse toCartItemResponse(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getImageUrl(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal());
    }

    public CartResponse toCartResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(this::toCartItemResponse)
                .toList();
        return new CartResponse(
                cart.getId(),
                cart.getUser().getId(),
                items.size(),
                cart.getTotalAmount(),
                items);
    }

    public WishlistResponse toWishlistResponse(Wishlist wishlist) {
        return new WishlistResponse(
                wishlist.getId(),
                wishlist.getProduct().getId(),
                wishlist.getProduct().getName(),
                wishlist.getProduct().getImageUrl(),
                wishlist.getProduct().getPrice());
    }

    public PaymentResponse toPaymentResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getAmount(),
                payment.getTransactionId(),
                payment.getPaidAt());
    }

    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getImageUrl(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal());
    }

    public OrderResponse toOrderResponse(Order order) {
        AddressResponse addressResponse =
                order.getShippingAddress() != null ? toAddressResponse(order.getShippingAddress()) : null;
        PaymentResponse paymentResponse =
                order.getPayment() != null ? toPaymentResponse(order.getPayment()) : null;
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toOrderItemResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getSubtotal(),
                order.getDiscountAmount(),
                order.getShippingAmount(),
                order.getTotalAmount(),
                order.getCoupon() != null ? order.getCoupon().getCode() : null,
                order.getOrderDate(),
                order.getEstimatedDeliveryDate(),
                addressResponse,
                paymentResponse,
                items);
    }

    public CouponResponse toCouponResponse(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                coupon.getMinimumOrderAmount(),
                coupon.getMaxDiscountAmount(),
                coupon.getExpiryDate(),
                coupon.isActive());
    }

    public ReviewResponse toReviewResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                review.getProduct().getName(),
                review.getUser().getId(),
                review.getUser().getFirstName() + " " + review.getUser().getLastName(),
                review.getRating(),
                review.getTitle(),
                review.getComment(),
                review.getCreatedAt());
    }
}
