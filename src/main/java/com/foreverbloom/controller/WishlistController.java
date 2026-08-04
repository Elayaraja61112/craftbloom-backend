package com.foreverbloom.controller;

import com.foreverbloom.dto.cart.CartResponse;
import com.foreverbloom.dto.wishlist.WishlistResponse;
import com.foreverbloom.service.WishlistService;
import com.foreverbloom.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Wishlist endpoints for the authenticated user")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    @Operation(summary = "Get the current user's wishlist")
    public ResponseEntity<ApiResponse<List<WishlistResponse>>> getWishlist() {
        return ResponseEntity.ok(ApiResponse.success(wishlistService.getWishlist()));
    }

    @PostMapping("/add/{productId}")
    @Operation(summary = "Add a product to the wishlist")
    public ResponseEntity<ApiResponse<WishlistResponse>> addToWishlist(@PathVariable Long productId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Added to wishlist", wishlistService.addToWishlist(productId)));
    }

    @DeleteMapping("/remove/{productId}")
    @Operation(summary = "Remove a product from the wishlist")
    public ResponseEntity<Void> removeByProductId(@PathVariable Long productId) {
        wishlistService.removeByProductId(productId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/move-to-cart/{productId}")
    @Operation(summary = "Move a wishlist product into the cart")
    public ResponseEntity<ApiResponse<CartResponse>> moveToCart(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success("Moved to cart", wishlistService.moveToCart(productId)));
    }

    @GetMapping("/check/{productId}")
    @Operation(summary = "Check whether a product is in the wishlist")
    public ResponseEntity<ApiResponse<Boolean>> isInWishlist(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success(wishlistService.isInWishlist(productId)));
    }
}
