package com.foreverbloom.service.impl;

import com.foreverbloom.dto.category.CategoryRequest;
import com.foreverbloom.dto.category.CategoryResponse;
import com.foreverbloom.entity.Category;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.DuplicateResourceException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.CategoryRepository;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.service.CategoryService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllActiveCategories() {
        return categoryRepository.findByActiveTrue().stream()
                .map(dtoMapper::toCategoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(dtoMapper::toCategoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {
        return dtoMapper.toCategoryResponse(getCategoryOrThrow(categoryId));
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Category already exists with name: " + request.name());
        }
        Category category = Category.builder()
                .name(request.name())
                .description(request.description())
                .imageUrl(request.imageUrl())
                .build();
        return dtoMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {
        Category category = getCategoryOrThrow(categoryId);
        if (!category.getName().equals(request.name()) && categoryRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Category already exists with name: " + request.name());
        }
        category.setName(request.name());
        category.setDescription(request.description());
        category.setImageUrl(request.imageUrl());
        return dtoMapper.toCategoryResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategoryImage(Long categoryId, String imageUrl) {
        Category category = getCategoryOrThrow(categoryId);
        category.setImageUrl(imageUrl);
        return dtoMapper.toCategoryResponse(category);
    }

    @Override
    @Transactional
    public void deleteCategory(Long categoryId) {
        Category category = getCategoryOrThrow(categoryId);
        if (productRepository.countByCategoryId(categoryId) > 0) {
            throw new BadRequestException("Cannot delete a category that still has products");
        }
        categoryRepository.delete(category);
    }

    private Category getCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
    }
}
