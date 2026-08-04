package com.foreverbloom.repository;

import com.foreverbloom.entity.Cart;
import com.foreverbloom.entity.CartItem;
import com.foreverbloom.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    List<CartItem> findByCartId(Long cartId);

    void deleteByCartId(Long cartId);
}
