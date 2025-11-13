package com.selvam.taskmanagement.service;


import com.selvam.taskmanagement.dto.request.CategoryRequest;
import com.selvam.taskmanagement.dto.response.CategoryResponse;

import java.security.Principal;
import java.util.List;

public interface CategoryService {
//    CategoryResponse createCategory(Long userId, CategoryRequest request);
    CategoryResponse createCategory(CategoryRequest request);
    List<CategoryResponse> getCategories();
    void deleteCategory(Long categoryId);
}
