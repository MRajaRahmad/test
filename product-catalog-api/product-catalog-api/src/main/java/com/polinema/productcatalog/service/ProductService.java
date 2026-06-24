package com.polinema.productcatalog.service;

import com.polinema.productcatalog.dto.filter.ProductFilter;
import com.polinema.productcatalog.dto.request.ProductRequest;
import com.polinema.productcatalog.dto.response.ProductResponse;
import com.polinema.productcatalog.model.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    Page<ProductResponse> getAll(Pageable pageable);
    ProductResponse getById(Long id);
    ProductResponse getBySku(String sku);
    List<ProductResponse> getActiveByCategory(Long categoryId);
    List<ProductResponse> search(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice);
    List<ProductResponse> filter(ProductFilter filter);
    List<ProductResponse> getLowStock(Integer threshold);
    ProductResponse create(ProductRequest request);
    ProductResponse update(Long id, ProductRequest request);
    ProductResponse partialUpdate(Long id, ProductRequest request);
    ProductResponse updateStatus(Long id, ProductStatus status);
    ProductResponse updateStock(Long id, Integer delta, String operation);
    void delete(Long id);
}
