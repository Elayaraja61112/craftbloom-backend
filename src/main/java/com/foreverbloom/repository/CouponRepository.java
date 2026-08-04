package com.foreverbloom.repository;

import com.foreverbloom.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

    Optional<Coupon> findByCode(String code);

    boolean existsByCode(String code);

    List<Coupon> findByActiveTrue();

    /**
     * Atomically increments a coupon's used count. Unlike a read-modify-write
     * on the managed entity, this is safe under concurrency and never collides
     * with the entity's optimistic-lock version column.
     */
    @Modifying
    @Query("UPDATE Coupon c SET c.usedCount = c.usedCount + 1 WHERE c.id = :couponId")
    int incrementUsedCount(@Param("couponId") Long couponId);
}
