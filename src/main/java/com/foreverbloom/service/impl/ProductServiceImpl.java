package com.foreverbloom.service.impl;

import com.foreverbloom.dto.product.ProductRequest;
import com.foreverbloom.dto.product.ProductResponse;
import com.foreverbloom.entity.Category;
import com.foreverbloom.entity.Product;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.CategoryRepository;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.service.ProductService;
import com.foreverbloom.util.DtoMapper;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "id", "name", "price", "stockQuantity", "createdAt", "updatedAt", "featured");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getActiveProducts(int page, int size, String sortBy, String sortDir) {
        return getFilteredProducts(null, null, null, null, null, null, page, size, sortBy, sortDir);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(Long categoryId, int page, int size, String sortBy,
                                                       String sortDir) {
        return getFilteredProducts(categoryId, null, null, null, null, null, page, size, sortBy, sortDir);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String keyword, int page, int size, String sortBy, String sortDir) {
        return getFilteredProducts(null, keyword, null, null, null, null, page, size, sortBy, sortDir);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getFeaturedProducts(int page, int size, String sortBy, String sortDir) {
        return getFilteredProducts(null, null, null, null, true, null, page, size, sortBy, sortDir);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getNewArrivals(int page, int size) {
        return getFilteredProducts(null, null, null, null, null, null, page, size, "createdAt", "desc");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getFilteredProducts(Long categoryId, String keyword, BigDecimal minPrice,
                                                     BigDecimal maxPrice, Boolean featured, Boolean inStock,
                                                     int page, int size, String sortBy, String sortDir) {
        Specification<Product> specification =
                buildSpecification(categoryId, keyword, minPrice, maxPrice, featured, inStock);
        return dtoMapper.toProductResponsePage(
                productRepository.findAll(specification, createPageable(page, size, sortBy, sortDir)));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        return dtoMapper.toProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = getCategoryOrThrow(request.categoryId());
        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .discountPrice(request.discountPrice())
                .stockQuantity(request.stockQuantity())
                .imageUrl(request.imageUrl())
                .featured(Boolean.TRUE.equals(request.featured()))
                .active(request.active() == null || request.active())
                .category(category)
                .build();
        return dtoMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        Category category = getCategoryOrThrow(request.categoryId());

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setDiscountPrice(request.discountPrice());
        product.setStockQuantity(request.stockQuantity());
        product.setImageUrl(request.imageUrl());
        product.setFeatured(request.featured() != null ? request.featured() : product.isFeatured());
        product.setActive(request.active() != null ? request.active() : product.isActive());
        product.setCategory(category);
        return dtoMapper.toProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProductImage(Long productId, String imageUrl) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        product.setImageUrl(imageUrl);
        return dtoMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        product.setActive(false);
    }

    private Specification<Product> buildSpecification(Long categoryId, String keyword, BigDecimal minPrice,
                                                      BigDecimal maxPrice, Boolean featured, Boolean inStock) {
        return (root, query, cb) -> {
            if (query.getResultType() == Product.class) {
                root.fetch("category", JoinType.LEFT);
            }
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (Boolean.TRUE.equals(featured)) {
                predicates.add(cb.isTrue(root.get("featured")));
            }
            if (Boolean.TRUE.equals(inStock)) {
                predicates.add(cb.greaterThan(root.get("stockQuantity"), 0));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Pageable createPageable(int page, int size, String sortBy, String sortDir) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String field = SORTABLE_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort.Direction direction =
                "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(safePage, safeSize, Sort.by(direction, field));
    }

    private Category getCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
    }
}
