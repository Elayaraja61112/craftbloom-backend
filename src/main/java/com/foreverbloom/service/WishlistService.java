package com.foreverbloom.service;

import com.foreverbloom.dto.cart.CartResponse;
import com.foreverbloom.dto.wishlist.WishlistResponse;

import java.util.List;

public interface WishlistService {

    List<WishlistResponse> getWishlist();

    WishlistResponse addToWishlist(Long productId);

    void removeByProductId(Long productId);

    boolean isInWishlist(Long productId);

    CartResponse moveToCart(Long productId);
}
