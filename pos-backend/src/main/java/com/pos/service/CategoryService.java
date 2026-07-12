package com.pos.service;

import com.pos.model.dto.request.CategoryRequest;
import com.pos.model.dto.response.CategoryResponse;
import java.util.List;

public interface CategoryService{
    List<CategoryResponse> findAll();
    List<CategoryResponse> findAllIncludingInactive();
    CategoryResponse findById(Long id);
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(Long id, CategoryRequest request);
    void delete(Long id);
    void toggleActive(Long id);
}