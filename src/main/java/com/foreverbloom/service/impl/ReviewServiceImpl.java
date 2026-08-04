package com.foreverbloom.service.impl;

import com.foreverbloom.dto.review.ProductRatingResponse;
import com.foreverbloom.dto.review.ReviewRequest;
import com.foreverbloom.dto.review.ReviewResponse;
import com.foreverbloom.entity.Product;
import com.foreverbloom.entity.Review;
import com.foreverbloom.entity.User;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.DuplicateResourceException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.repository.ReviewRepository;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.ReviewService;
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

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsByProduct(Long productId, int page, int size) {
        getProduct(productId);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return reviewRepository.findByProductId(productId, pageable).map(dtoMapper::toReviewResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductRatingResponse getProductRating(Long productId) {
        Product product = getProduct(productId);
        Double average = reviewRepository.findAverageRatingByProduct(product);
        BigDecimal roundedAverage = average != null
                ? BigDecimal.valueOf(average).setScale(2, RoundingMode.HALF_UP)
                : null;
        return new ProductRatingResponse(productId, roundedAverage, reviewRepository.countByProductId(productId));
    }

    @Override
    @Transactional
    public ReviewResponse addReview(ReviewRequest request) {
        Product product = productRepository.findById(request.productId())
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.productId()));
        User user = securityUtils.getCurrentUser();

        if (reviewRepository.existsByUserIdAndProductId(user.getId(), product.getId())) {
            throw new DuplicateResourceException("You have already reviewed this product");
        }

        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(request.rating())
                .title(request.title())
                .comment(request.comment())
                .build();
        return dtoMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(Long reviewId, ReviewRequest request) {
        Review review = getOwnedReview(reviewId);
        if (!review.getProduct().getId().equals(request.productId())) {
            throw new BadRequestException("The product of a review cannot be changed");
        }
        review.setRating(request.rating());
        review.setTitle(request.title());
        review.setComment(request.comment());
        return dtoMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = getOwnedReview(reviewId);
        reviewRepository.delete(review);
    }

    private Review getOwnedReview(Long reviewId) {
        Long userId = securityUtils.getCurrentUserId();
        return reviewRepository.findById(reviewId)
                .filter(review -> review.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
    }
}
