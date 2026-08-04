package com.foreverbloom.service;

import com.foreverbloom.dto.product.ProductRequest;
import com.foreverbloom.dto.product.ProductResponse;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

public interface ProductService {

    Page<ProductResponse> getActiveProducts(int page, int size, String sortBy, String sortDir);

    Page<ProductResponse> getProductsByCategory(Long categoryId, int page, int size, String sortBy, String sortDir);

    Page<ProductResponse> searchProducts(String keyword, int page, int size, String sortBy, String sortDir);

    Page<ProductResponse> getFeaturedProducts(int page, int size, String sortBy, String sortDir);

    Page<ProductResponse> getNewArrivals(int page, int size);

    Page<ProductResponse> getFilteredProducts(Long categoryId, String keyword, BigDecimal minPrice, BigDecimal maxPrice,
                                              Boolean featured, Boolean inStock, int page, int size,
                                              String sortBy, String sortDir);

    ProductResponse getProductById(Long productId);

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long productId, ProductRequest request);

    ProductResponse updateProductImage(Long productId, String imageUrl);

    void deleteProduct(Long productId);
}
