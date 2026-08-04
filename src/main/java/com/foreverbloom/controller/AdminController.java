package com.foreverbloom.controller;

import com.foreverbloom.dto.admin.AdminStatsResponse;
import com.foreverbloom.dto.admin.DashboardResponse;
import com.foreverbloom.dto.admin.RevenueResponse;
import com.foreverbloom.dto.auth.UserResponse;
import com.foreverbloom.dto.category.CategoryRequest;
import com.foreverbloom.dto.category.CategoryResponse;
import com.foreverbloom.dto.contact.ContactMessageReplyRequest;
import com.foreverbloom.dto.contact.ContactMessageResponse;
import com.foreverbloom.dto.coupon.CouponRequest;
import com.foreverbloom.dto.coupon.CouponResponse;
import com.foreverbloom.dto.order.OrderResponse;
import com.foreverbloom.dto.order.OrderStatusRequest;
import com.foreverbloom.dto.product.ProductRequest;
import com.foreverbloom.dto.product.ProductResponse;
import com.foreverbloom.dto.review.ReviewResponse;
import com.foreverbloom.entity.enums.RoleName;
import com.foreverbloom.service.AdminService;
import com.foreverbloom.service.CategoryService;
import com.foreverbloom.service.ContactMessageService;
import com.foreverbloom.service.CouponService;
import com.foreverbloom.service.ImageUploadService;
import com.foreverbloom.service.ProductService;
import com.foreverbloom.util.ApiResponse;
import com.foreverbloom.util.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Administrator-only management endpoints")
public class AdminController {

    private final AdminService adminService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final CouponService couponService;
    private final ContactMessageService contactMessageService;
    private final ImageUploadService imageUploadService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboard()));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get detailed dashboard statistics")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getStats()));
    }

    @GetMapping("/revenue")
    @Operation(summary = "Get revenue summary")
    public ResponseEntity<ApiResponse<RevenueResponse>> getRevenue() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getRevenue()));
    }

    // ---------- Users ----------

    @GetMapping("/users")
    @Operation(summary = "List all users (paginated)")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers(page, size)));
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "Get a user by id")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUserById(userId)));
    }

    @PatchMapping("/users/{userId}/role")
    @Operation(summary = "Update a user's role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Long userId,
            @RequestParam RoleName roleName) {
        return ResponseEntity.ok(ApiResponse.success("Role updated", adminService.updateUserRole(userId, roleName)));
    }

    @PatchMapping("/users/{userId}/enabled")
    @Operation(summary = "Enable or disable a user account")
    public ResponseEntity<ApiResponse<UserResponse>> setUserEnabled(
            @PathVariable Long userId,
            @RequestParam boolean enabled) {
        return ResponseEntity.ok(ApiResponse.success("Account status updated", adminService.setUserEnabled(userId, enabled)));
    }

    // ---------- Products ----------

    @GetMapping("/products")
    @Operation(summary = "List all products (paginated, includes inactive)")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllProducts(page, size)));
    }

    @PostMapping("/products")
    @Operation(summary = "Create a product")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created", productService.createProduct(request)));
    }

    @PutMapping("/products/{productId}")
    @Operation(summary = "Update a product")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Product updated", productService.updateProduct(productId, request)));
    }

    @PostMapping(value = "/products/{productId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a product image to Cloudinary and store its URL")
    public ResponseEntity<ApiResponse<ProductResponse>> uploadProductImage(
            @PathVariable Long productId,
            @RequestParam("file") MultipartFile file) {
        String imageUrl = imageUploadService.uploadImage(file);
        return ResponseEntity.ok(ApiResponse.success("Image uploaded successfully",
                productService.updateProductImage(productId, imageUrl)));
    }

    @DeleteMapping("/products/{productId}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.ok(ApiResponse.success("Product deleted", null));
    }

    // ---------- Categories ----------

    @PostMapping("/categories")
    @Operation(summary = "Create a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created", categoryService.createCategory(request)));
    }

    @PutMapping("/categories/{categoryId}")
    @Operation(summary = "Update a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Category updated", categoryService.updateCategory(categoryId, request)));
    }

    @DeleteMapping("/categories/{categoryId}")
    @Operation(summary = "Delete a category")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));
    }

    @PostMapping(value = "/categories/{categoryId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a category image to Cloudinary and store its URL")
    public ResponseEntity<ApiResponse<CategoryResponse>> uploadCategoryImage(
            @PathVariable Long categoryId,
            @RequestParam("file") MultipartFile file) {
        String imageUrl = imageUploadService.uploadImage(file);
        return ResponseEntity.ok(ApiResponse.success("Image uploaded successfully",
                categoryService.updateCategoryImage(categoryId, imageUrl)));
    }

    // ---------- Orders ----------

    @GetMapping("/orders")
    @Operation(summary = "List all orders (paginated)")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrders(
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllOrders(page, size)));
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get an order by id")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getOrderById(orderId)));
    }

    @RequestMapping(path = "/orders/{orderId}/status", method = {RequestMethod.PUT, RequestMethod.PATCH})
    @Operation(summary = "Update an order's status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Order status updated",
                adminService.updateOrderStatus(orderId, request.status())));
    }

    // ---------- Coupons ----------

    @PostMapping("/coupons")
    @Operation(summary = "Create a coupon")
    public ResponseEntity<ApiResponse<CouponResponse>> createCoupon(@Valid @RequestBody CouponRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Coupon created", couponService.createCoupon(request)));
    }

    @PutMapping("/coupons/{couponId}")
    @Operation(summary = "Update a coupon")
    public ResponseEntity<ApiResponse<CouponResponse>> updateCoupon(
            @PathVariable Long couponId,
            @Valid @RequestBody CouponRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Coupon updated", couponService.updateCoupon(couponId, request)));
    }

    @DeleteMapping("/coupons/{couponId}")
    @Operation(summary = "Delete a coupon")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(@PathVariable Long couponId) {
        couponService.deleteCoupon(couponId);
        return ResponseEntity.ok(ApiResponse.success("Coupon deleted", null));
    }

    // ---------- Reviews ----------

    @GetMapping("/reviews")
    @Operation(summary = "List all product reviews (paginated)")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getReviews(
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllReviews(page, size)));
    }

    @DeleteMapping("/reviews/{reviewId}")
    @Operation(summary = "Delete a review")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        adminService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Review deleted", null));
    }

    // ---------- Contact messages ----------

    @GetMapping("/messages")
    @Operation(summary = "List contact form messages (paginated)")
    public ResponseEntity<ApiResponse<Page<ContactMessageResponse>>> getMessages(
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(ApiResponse.success(contactMessageService.getMessages(page, size)));
    }

    @GetMapping("/messages/unread-count")
    @Operation(summary = "Count unread contact messages")
    public ResponseEntity<ApiResponse<Long>> getUnreadMessageCount() {
        return ResponseEntity.ok(ApiResponse.success(contactMessageService.getUnreadCount()));
    }

    @GetMapping("/messages/{messageId}")
    @Operation(summary = "Get a single contact message")
    public ResponseEntity<ApiResponse<ContactMessageResponse>> getMessage(@PathVariable Long messageId) {
        return ResponseEntity.ok(ApiResponse.success(contactMessageService.getMessage(messageId)));
    }

    @PatchMapping("/messages/{messageId}/read")
    @Operation(summary = "Mark a contact message as read or unread")
    public ResponseEntity<ApiResponse<ContactMessageResponse>> markMessageRead(
            @PathVariable Long messageId,
            @RequestParam(defaultValue = "true") boolean read) {
        return ResponseEntity.ok(ApiResponse.success("Message status updated",
                contactMessageService.markRead(messageId, read)));
    }

    @PostMapping("/messages/{messageId}/reply")
    @Operation(summary = "Store an admin reply for a contact message")
    public ResponseEntity<ApiResponse<ContactMessageResponse>> replyToMessage(
            @PathVariable Long messageId,
            @Valid @RequestBody ContactMessageReplyRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Reply saved",
                contactMessageService.reply(messageId, request.replyText())));
    }

    @PatchMapping("/messages/{messageId}/archive")
    @Operation(summary = "Archive a contact message")
    public ResponseEntity<ApiResponse<ContactMessageResponse>> archiveMessage(@PathVariable Long messageId) {
        return ResponseEntity.ok(ApiResponse.success("Message archived",
                contactMessageService.archive(messageId)));
    }

    @DeleteMapping("/messages/{messageId}")
    @Operation(summary = "Permanently delete a contact message")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(@PathVariable Long messageId) {
        contactMessageService.deleteMessage(messageId);
        return ResponseEntity.ok(ApiResponse.success("Message deleted", null));
    }
}
