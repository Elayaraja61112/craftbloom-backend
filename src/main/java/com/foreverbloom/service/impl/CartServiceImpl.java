package com.foreverbloom.service.impl;

import com.foreverbloom.dto.cart.CartItemRequest;
import com.foreverbloom.dto.cart.CartResponse;
import com.foreverbloom.dto.cart.UpdateCartItemRequest;
import com.foreverbloom.entity.Cart;
import com.foreverbloom.entity.CartItem;
import com.foreverbloom.entity.Product;
import com.foreverbloom.entity.User;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.CartItemRepository;
import com.foreverbloom.repository.CartRepository;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.CartService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart() {
        return dtoMapper.toCartResponse(getOrCreateCart());
    }

    @Override
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        Cart cart = getOrCreateCart();
        Product product = getActiveProductOrThrow(request.productId());

        CartItem item = cartItemRepository.findByCartAndProduct(cart, product).orElse(null);
        if (item == null) {
            item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.quantity())
                    .unitPrice(effectivePrice(product))
                    .build();
        } else {
            item.setQuantity(item.getQuantity() + request.quantity());
        }

        validateStock(item, product);
        item.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        cartItemRepository.save(item);

        recalculate(cart);
        return dtoMapper.toCartResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse updateItemQuantity(Long cartItemId, UpdateCartItemRequest request) {
        CartItem item = getOwnedCartItem(cartItemId);
        item.setQuantity(request.quantity());
        validateStock(item, item.getProduct());
        item.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        cartItemRepository.save(item);

        Cart cart = item.getCart();
        recalculate(cart);
        return dtoMapper.toCartResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse increaseItemQuantity(Long cartItemId) {
        CartItem item = getOwnedCartItem(cartItemId);
        item.setQuantity(item.getQuantity() + 1);
        validateStock(item, item.getProduct());
        item.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        cartItemRepository.save(item);

        Cart cart = item.getCart();
        recalculate(cart);
        return dtoMapper.toCartResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse decreaseItemQuantity(Long cartItemId) {
        CartItem item = getOwnedCartItem(cartItemId);
        Cart cart = item.getCart();

        if (item.getQuantity() <= 1) {
            cart.getItems().remove(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(item.getQuantity() - 1);
            item.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            cartItemRepository.save(item);
        }

        recalculate(cart);
        return dtoMapper.toCartResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void removeItem(Long cartItemId) {
        CartItem item = getOwnedCartItem(cartItemId);
        Cart cart = item.getCart();
        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        recalculate(cart);
        cartRepository.save(cart);
    }

    @Override
    @Transactional
    public void clearCart() {
        Cart cart = getOrCreateCart();
        cartItemRepository.deleteByCartId(cart.getId());
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart() {
        User user = securityUtils.getCurrentUser();
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    private CartItem getOwnedCartItem(Long cartItemId) {
        Long userId = securityUtils.getCurrentUserId();
        return cartItemRepository.findById(cartItemId)
                .filter(item -> item.getCart().getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));
    }

    private Product getActiveProductOrThrow(Long productId) {
        return productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
    }

    private BigDecimal effectivePrice(Product product) {
        return product.getDiscountPrice() != null ? product.getDiscountPrice() : product.getPrice();
    }

    private void validateStock(CartItem item, Product product) {
        if (item.getQuantity() > product.getStockQuantity()) {
            throw new BadRequestException("Insufficient stock for product '" + product.getName()
                    + "'. Available: " + product.getStockQuantity());
        }
    }

    private void recalculate(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        BigDecimal total = items.stream()
                .map(CartItem::getSubtotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.setTotalAmount(total);
    }
}
