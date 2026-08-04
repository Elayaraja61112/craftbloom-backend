package com.foreverbloom.repository;

import com.foreverbloom.entity.Product;
import com.foreverbloom.entity.Review;
import com.foreverbloom.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByProductId(Long productId, Pageable pageable);

    Optional<Review> findByUserIdAndProductId(Long userId, Long productId);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    long countByProductId(Long productId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product = :product")
    Double findAverageRatingByProduct(@Param("product") Product product);

    /**
     * One aggregate query for a whole set of products, avoiding the classic
     * N+1 rating lookup when rendering product lists/pages.
     *
     * @return rows of {@code [productId, averageRating]}
     */
    @Query("SELECT r.product.id, AVG(r.rating) FROM Review r WHERE r.product.id IN :productIds GROUP BY r.product.id")
    List<Object[]> findAverageRatingsByProductIds(@Param("productIds") Collection<Long> productIds);
}
