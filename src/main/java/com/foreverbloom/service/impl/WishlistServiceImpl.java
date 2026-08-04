package com.foreverbloom.service.impl;

import com.foreverbloom.dto.cart.CartItemRequest;
import com.foreverbloom.dto.cart.CartResponse;
import com.foreverbloom.dto.wishlist.WishlistResponse;
import com.foreverbloom.entity.Product;
import com.foreverbloom.entity.User;
import com.foreverbloom.entity.Wishlist;
import com.foreverbloom.exception.DuplicateResourceException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.repository.WishlistRepository;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.CartService;
import com.foreverbloom.service.WishlistService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<WishlistResponse> getWishlist() {
        Long userId = securityUtils.getCurrentUserId();
        return wishlistRepository.findByUserId(userId).stream()
                .map(dtoMapper::toWishlistResponse)
                .toList();
    }

    @Override
    @Transactional
    public WishlistResponse addToWishlist(Long productId) {
        User user = securityUtils.getCurrentUser();
        Product product = getActiveProductOrThrow(productId);

        if (wishlistRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            throw new DuplicateResourceException("Product is already in the wishlist: " + product.getName());
        }

        Wishlist entry = Wishlist.builder()
                .user(user)
                .product(product)
                .build();
        return dtoMapper.toWishlistResponse(wishlistRepository.save(entry));
    }

    @Override
    @Transactional
    public void removeByProductId(Long productId) {
        Long userId = securityUtils.getCurrentUserId();
        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new ResourceNotFoundException("Wishlist", "productId", productId);
        }
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isInWishlist(Long productId) {
        return wishlistRepository.existsByUserIdAndProductId(securityUtils.getCurrentUserId(), productId);
    }

    @Override
    @Transactional
    public CartResponse moveToCart(Long productId) {
        Long userId = securityUtils.getCurrentUserId();
        getActiveProductOrThrow(productId);

        Wishlist entry = wishlistRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist", "productId", productId));

        CartResponse cart = cartService.addItem(new CartItemRequest(productId, 1));
        wishlistRepository.delete(entry);
        return cart;
    }

    private Product getActiveProductOrThrow(Long productId) {
        return productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
    }
}
