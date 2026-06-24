package com.polinema.productcatalog.controller;

import com.polinema.productcatalog.dto.filter.ProductFilter;
import com.polinema.productcatalog.dto.request.ProductRequest;
import com.polinema.productcatalog.dto.response.ApiResponse;
import com.polinema.productcatalog.dto.response.PageResponse;
import com.polinema.productcatalog.dto.response.ProductResponse;
import com.polinema.productcatalog.dto.request.BulkStatusRequest;
import com.polinema.productcatalog.dto.response.BulkOperationResult;
import com.polinema.productcatalog.exception.BusinessException;
import com.polinema.productcatalog.model.entity.ProductStatus;
import com.polinema.productcatalog.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAll(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "dir", defaultValue = "asc") String dir) {

        // Enforce max size limit of 50
        if (size > 50) {
            size = 50;
        }

        Sort sort = "desc".equalsIgnoreCase(dir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ProductResponse> productPage = productService.getAll(pageable);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Berhasil mengambil data produk",
                PageResponse.from(productPage)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(@PathVariable Long id) {
        ProductResponse detail = productService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil detail produk", detail));
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ApiResponse<ProductResponse>> getBySku(@PathVariable String sku) {
        ProductResponse detail = productService.getBySku(sku);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil detail produk by SKU", detail));
    }

    @GetMapping("/category/{catId}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getByCategory(@PathVariable Long catId) {
        List<ProductResponse> products = productService.getActiveByCategory(catId);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil produk per kategori", products));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> search(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice) {
        
        List<ProductResponse> results = productService.search(keyword, categoryId, minPrice, maxPrice);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mencari produk", results));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> filter(
            @ModelAttribute ProductFilter filter) {
        List<ProductResponse> results = productService.filter(filter);
        return ResponseEntity.ok(ApiResponse.success("Berhasil memfilter produk", results));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getLowStock(
            @RequestParam(value = "threshold", required = false, defaultValue = "10") Integer threshold) {
        List<ProductResponse> products = productService.getLowStock(threshold);
        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil produk dengan stok rendah", products));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(
            @Valid @RequestBody ProductRequest request) {
        ProductResponse created = productService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location)
                .body(ApiResponse.success("Produk berhasil dibuat", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse updated = productService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Produk berhasil diperbarui", updated));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> partialUpdate(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {
        ProductResponse updated = productService.partialUpdate(id, request);
        return ResponseEntity.ok(ApiResponse.success("Produk berhasil diperbarui sebagian", updated));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam("status") String statusStr) {
        
        ProductStatus status;
        try {
            status = ProductStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BusinessException("Status tidak valid", "INVALID_STATUS");
        }
        
        ProductResponse updated = productService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Status produk berhasil diperbarui", updated));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStock(
            @PathVariable Long id,
            @RequestParam("delta") Integer delta,
            @RequestParam("operation") String operation) {
        ProductResponse updated = productService.updateStock(id, delta, operation);
        return ResponseEntity.ok(ApiResponse.success("Stok produk berhasil diperbarui", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Produk berhasil dihapus", null));
    }

    @PostMapping("/bulk-status")
    public ResponseEntity<ApiResponse<BulkOperationResult>> bulkUpdateStatus(
            @Valid @RequestBody BulkStatusRequest request) {
        
        int totalRequested = request.getProductIds() != null ? request.getProductIds().size() : 0;
        int succeeded = 0;
        int failed = 0;
        java.util.List<Long> successIds = new java.util.ArrayList<>();
        java.util.Map<Long, String> errorMessages = new java.util.HashMap<>();

        if (totalRequested > 0) {
            ProductStatus status;
            try {
                status = ProductStatus.valueOf(request.getStatus().toUpperCase());
                for (Long id : request.getProductIds()) {
                    try {
                        productService.updateStatus(id, status);
                        succeeded++;
                        successIds.add(id);
                    } catch (Exception e) {
                        failed++;
                        errorMessages.put(id, e.getMessage());
                    }
                }
            } catch (IllegalArgumentException | NullPointerException e) {
                for (Long id : request.getProductIds()) {
                    failed++;
                    errorMessages.put(id, "Status tidak valid");
                }
            }
        }

        BulkOperationResult result = BulkOperationResult.builder()
                .totalRequested(totalRequested)
                .succeeded(succeeded)
                .failed(failed)
                .successIds(successIds)
                .errorMessages(errorMessages)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Operasi bulk status selesai", result));
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<ApiResponse<BulkOperationResult>> bulkDelete(
            @RequestBody java.util.List<Long> productIds) {
        
        int totalRequested = productIds != null ? productIds.size() : 0;
        int succeeded = 0;
        int failed = 0;
        java.util.List<Long> successIds = new java.util.ArrayList<>();
        java.util.Map<Long, String> errorMessages = new java.util.HashMap<>();

        if (totalRequested > 0) {
            for (Long id : productIds) {
                try {
                    productService.delete(id);
                    succeeded++;
                    successIds.add(id);
                } catch (Exception e) {
                    failed++;
                    errorMessages.put(id, e.getMessage());
                }
            }
        }

        BulkOperationResult result = BulkOperationResult.builder()
                .totalRequested(totalRequested)
                .succeeded(succeeded)
                .failed(failed)
                .successIds(successIds)
                .errorMessages(errorMessages)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Operasi bulk delete selesai", result));
    }
}
