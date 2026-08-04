package com.foreverbloom.service;

import com.foreverbloom.dto.category.CategoryRequest;
import com.foreverbloom.dto.category.CategoryResponse;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> getAllActiveCategories();

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long categoryId);

    CategoryResponse createCategory(CategoryRequest request);

    CategoryResponse updateCategory(Long categoryId, CategoryRequest request);

    CategoryResponse updateCategoryImage(Long categoryId, String imageUrl);

    void deleteCategory(Long categoryId);
}
