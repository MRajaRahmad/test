package com.polinema.productcatalog.service.impl;

import com.polinema.productcatalog.dto.request.CategoryRequest;
import com.polinema.productcatalog.dto.response.CategoryResponse;
import com.polinema.productcatalog.exception.BusinessException;
import com.polinema.productcatalog.exception.ConflictException;
import com.polinema.productcatalog.exception.ResourceNotFoundException;
import com.polinema.productcatalog.model.entity.Category;
import com.polinema.productcatalog.repository.CategoryRepository;
import com.polinema.productcatalog.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<CategoryResponse> findAll(String keyword, Boolean activeOnly) {
        List<Category> categories;

        if (Boolean.TRUE.equals(activeOnly)) {
            categories = categoryRepository.findByActiveTrue();
        } else if (keyword != null && !keyword.isBlank()) {
            categories = categoryRepository.findByNameContainingIgnoreCase(keyword);
        } else {
            categories = categoryRepository.findAll();
        }

        return categories.stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse findById(Long id) {
        Category category = findCategoryById(id);
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException("Kategori dengan nama '" + request.getName() + "' sudah ada");
        }

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .build();

        category = categoryRepository.save(category);
        log.info("Category created: {} (id={})", category.getName(), category.getId());
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findCategoryById(id);

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
            throw new ConflictException("Kategori dengan nama '" + request.getName() + "' sudah ada");
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());

        category = categoryRepository.save(category);
        log.info("Category updated: {} (id={})", category.getName(), category.getId());
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse toggleActive(Long id) {
        Category category = findCategoryById(id);
        category.setActive(!category.getActive());
        category = categoryRepository.save(category);
        log.info("Category toggled active: {} -> {} (id={})", !category.getActive(), category.getActive(), category.getId());
        return toResponse(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = findCategoryById(id);

        if (!category.getProducts().isEmpty()) {
            throw new BusinessException(
                    "Kategori '" + category.getName() + "' masih memiliki " + category.getProducts().size() + " produk dan tidak dapat dihapus",
                    "CATEGORY_HAS_PRODUCTS"
            );
        }

        categoryRepository.delete(category);
        log.info("Category deleted: {} (id={})", category.getName(), category.getId());
    }

    private Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori dengan ID " + id + " tidak ditemukan"));
    }

    private CategoryResponse toResponse(Category category) {
        Long productCount = categoryRepository.countActiveProductsByCategoryId(category.getId());

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .active(category.getActive())
                .productCount(productCount)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
