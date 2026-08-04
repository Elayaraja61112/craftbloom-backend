package com.foreverbloom.service;

import com.foreverbloom.dto.cart.CartItemRequest;
import com.foreverbloom.dto.cart.CartResponse;
import com.foreverbloom.dto.cart.UpdateCartItemRequest;

public interface CartService {

    CartResponse getCart();

    CartResponse addItem(CartItemRequest request);

    CartResponse updateItemQuantity(Long cartItemId, UpdateCartItemRequest request);

    CartResponse increaseItemQuantity(Long cartItemId);

    CartResponse decreaseItemQuantity(Long cartItemId);

    void removeItem(Long cartItemId);

    void clearCart();
}
