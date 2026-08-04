package com.foreverbloom.controller;

import com.foreverbloom.dto.cart.CartItemRequest;
import com.foreverbloom.dto.cart.CartResponse;
import com.foreverbloom.dto.cart.UpdateCartItemRequest;
import com.foreverbloom.service.CartService;
import com.foreverbloom.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart endpoints for the authenticated user")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get the current user's cart")
    public ResponseEntity<ApiResponse<CartResponse>> getCart() {
        return ResponseEntity.ok(ApiResponse.success(cartService.getCart()));
    }

    @PostMapping("/add")
    @Operation(summary = "Add a product to the cart")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(@Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item added to cart", cartService.addItem(request)));
    }

    @PutMapping("/update/{cartItemId}")
    @Operation(summary = "Set the quantity of a cart item")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cart item updated",
                cartService.updateItemQuantity(cartItemId, request)));
    }

    @PostMapping("/increase/{cartItemId}")
    @Operation(summary = "Increase a cart item quantity by one")
    public ResponseEntity<ApiResponse<CartResponse>> increaseItem(@PathVariable Long cartItemId) {
        return ResponseEntity.ok(ApiResponse.success("Cart item increased",
                cartService.increaseItemQuantity(cartItemId)));
    }

    @PostMapping("/decrease/{cartItemId}")
    @Operation(summary = "Decrease a cart item quantity by one (removes item at zero)")
    public ResponseEntity<ApiResponse<CartResponse>> decreaseItem(@PathVariable Long cartItemId) {
        return ResponseEntity.ok(ApiResponse.success("Cart item decreased",
                cartService.decreaseItemQuantity(cartItemId)));
    }

    @DeleteMapping("/remove/{cartItemId}")
    @Operation(summary = "Remove an item from the cart")
    public ResponseEntity<Void> removeItem(@PathVariable Long cartItemId) {
        cartService.removeItem(cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    @Operation(summary = "Clear the entire cart")
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart();
        return ResponseEntity.noContent().build();
    }
}
