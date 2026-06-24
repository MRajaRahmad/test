package com.polinema.productcatalog.service.impl;

import com.polinema.productcatalog.dto.filter.ProductFilter;
import com.polinema.productcatalog.dto.request.ProductRequest;
import com.polinema.productcatalog.dto.response.ProductResponse;
import com.polinema.productcatalog.exception.BusinessException;
import com.polinema.productcatalog.exception.ConflictException;
import com.polinema.productcatalog.exception.ResourceNotFoundException;
import com.polinema.productcatalog.model.entity.Category;
import com.polinema.productcatalog.model.entity.Product;
import com.polinema.productcatalog.model.entity.ProductStatus;
import com.polinema.productcatalog.repository.CategoryRepository;
import com.polinema.productcatalog.repository.ProductRepository;
import com.polinema.productcatalog.repository.specification.ProductSpecification;
import com.polinema.productcatalog.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public Page<ProductResponse> getAll(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan"));
        return toResponse(product);
    }

    @Override
    public ProductResponse getBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan SKU tersebut tidak ditemukan"));
        return toResponse(product);
    }

    @Override
    public List<ProductResponse> getActiveByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Kategori tidak ditemukan");
        }
        return productRepository.findByCategoryIdAndStatus(categoryId, ProductStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> search(String keyword, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.searchActive(keyword, categoryId, minPrice, maxPrice)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> filter(ProductFilter filter) {
        return productRepository.findAll(ProductSpecification.filterBy(filter))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> getLowStock(Integer threshold) {
        int val = threshold != null ? threshold : 10;
        return productRepository.findByStockLessThanEqual(val)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        // Validate category
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan"));

        // Validate unique SKU
        if (request.getSku() != null && !request.getSku().isBlank()) {
            if (productRepository.existsBySku(request.getSku())) {
                throw new ConflictException("SKU sudah terdaftar");
            }
        }

        Product product = Product.builder()
                .name(request.getName())
                .sku(request.getSku())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .imageUrl(request.getImageUrl())
                .status(ProductStatus.ACTIVE)
                .category(category)
                .build();

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan"));

        // Validate unique SKU
        if (request.getSku() != null && !request.getSku().isBlank()) {
            if (productRepository.existsBySkuAndIdNot(request.getSku(), id)) {
                throw new ConflictException("SKU sudah terdaftar");
            }
        }

        existing.setName(request.getName());
        existing.setSku(request.getSku());
        existing.setDescription(request.getDescription());
        existing.setPrice(request.getPrice());
        existing.setStock(request.getStock());
        existing.setImageUrl(request.getImageUrl());
        existing.setCategory(category);

        Product updated = productRepository.save(existing);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public ProductResponse partialUpdate(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan"));

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan"));
            existing.setCategory(category);
        }

        if (request.getSku() != null && !request.getSku().isBlank()) {
            if (productRepository.existsBySkuAndIdNot(request.getSku(), id)) {
                throw new ConflictException("SKU sudah terdaftar");
            }
            existing.setSku(request.getSku());
        }

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getDescription() != null) {
            existing.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            existing.setPrice(request.getPrice());
        }
        if (request.getStock() != null) {
            existing.setStock(request.getStock());
        }
        if (request.getImageUrl() != null) {
            existing.setImageUrl(request.getImageUrl());
        }

        Product updated = productRepository.save(existing);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public ProductResponse updateStatus(Long id, ProductStatus status) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan"));

        if (status == null) {
            throw new BusinessException("Status tidak valid", "INVALID_STATUS");
        }

        existing.setStatus(status);
        Product updated = productRepository.save(existing);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public ProductResponse updateStock(Long id, Integer delta, String operation) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan"));

        if (delta == null || delta <= 0) {
            throw new BusinessException("Jumlah stock tidak valid", "INVALID_QUANTITY");
        }

        if ("increment".equalsIgnoreCase(operation)) {
            existing.setStock(existing.getStock() + delta);
        } else if ("decrement".equalsIgnoreCase(operation)) {
            if (existing.getStock() < delta) {
                throw new BusinessException("Stok tidak mencukupi", "INSUFFICIENT_STOCK");
            }
            existing.setStock(existing.getStock() - delta);
        } else {
            throw new BusinessException("Operasi tidak valid", "INVALID_OPERATION");
        }

        Product updated = productRepository.save(existing);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan"));
        productRepository.delete(existing);
    }

    // Explicitly fetching category lazy details inside transactional scope to map Response
    private ProductResponse toResponse(Product p) {
        Long categoryId = null;
        String categoryName = null;
        if (p.getCategory() != null) {
            categoryId = p.getCategory().getId();
            categoryName = p.getCategory().getName();
        }
        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .sku(p.getSku())
                .description(p.getDescription())
                .price(p.getPrice())
                .stock(p.getStock())
                .imageUrl(p.getImageUrl())
                .status(p.getStatus())
                .categoryId(categoryId)
                .categoryName(categoryName)
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
