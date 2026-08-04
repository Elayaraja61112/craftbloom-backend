package com.foreverbloom.controller;

import com.foreverbloom.dto.review.ProductRatingResponse;
import com.foreverbloom.dto.review.ReviewRequest;
import com.foreverbloom.dto.review.ReviewResponse;
import com.foreverbloom.service.ReviewService;
import com.foreverbloom.util.ApiResponse;
import com.foreverbloom.util.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Product review endpoints")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/product/{productId}")
    @Operation(summary = "List reviews for a product (paginated)")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getReviewsByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = Constants.DEFAULT_PAGE_SIZE) int size) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewsByProduct(productId, page, size)));
    }

    @GetMapping("/product/{productId}/rating")
    @Operation(summary = "Get the average rating and review count for a product")
    public ResponseEntity<ApiResponse<ProductRatingResponse>> getProductRating(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getProductRating(productId)));
    }

    @PostMapping
    @Operation(summary = "Add a review for a product")
    public ResponseEntity<ApiResponse<ReviewResponse>> addReview(@Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review submitted", reviewService.addReview(request)));
    }

    @PutMapping("/{reviewId}")
    @Operation(summary = "Update the current user's review")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Review updated", reviewService.updateReview(reviewId, request)));
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete the current user's review")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Review deleted", null));
    }
}
