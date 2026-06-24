package com.polinema.productcatalog.service;

import com.polinema.productcatalog.dto.request.CategoryRequest;
import com.polinema.productcatalog.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> findAll(String keyword, Boolean activeOnly);

    CategoryResponse findById(Long id);

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    CategoryResponse toggleActive(Long id);

    void delete(Long id);
}
