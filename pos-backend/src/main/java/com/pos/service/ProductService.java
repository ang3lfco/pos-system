package com.pos.service;

import com.pos.model.dto.request.ProductRequest;
import com.pos.model.dto.response.ProductResponse;
import java.util.List;

public interface ProductService{
    List<ProductResponse> findAll();
    List<ProductResponse> findAllIncludingInactive();
    List<ProductResponse> findByCategory(Long categoryId);
    List<ProductResponse> search(String query);
    ProductResponse findById(Long id);
    ProductResponse create(ProductRequest request);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
    void toggleActive(Long id);
}