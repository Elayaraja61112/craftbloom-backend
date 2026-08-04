package com.foreverbloom.service;

import com.foreverbloom.dto.review.ProductRatingResponse;
import com.foreverbloom.dto.review.ReviewRequest;
import com.foreverbloom.dto.review.ReviewResponse;
import org.springframework.data.domain.Page;

public interface ReviewService {

    Page<ReviewResponse> getReviewsByProduct(Long productId, int page, int size);

    ProductRatingResponse getProductRating(Long productId);

    ReviewResponse addReview(ReviewRequest request);

    ReviewResponse updateReview(Long reviewId, ReviewRequest request);

    void deleteReview(Long reviewId);
}
