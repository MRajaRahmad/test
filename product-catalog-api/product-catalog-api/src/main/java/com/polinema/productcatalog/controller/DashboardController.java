package com.polinema.productcatalog.controller;

import com.polinema.productcatalog.dto.response.ApiResponse;
import com.polinema.productcatalog.model.entity.ProductStatus;
import com.polinema.productcatalog.repository.CategoryRepository;
import com.polinema.productcatalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSummary() {
        Map<String, Object> summary = new HashMap<>();

        long totalProducts = productRepository.count();
        long activeProducts = productRepository.countByStatus(ProductStatus.ACTIVE);
        long inactiveProducts = productRepository.countByStatus(ProductStatus.INACTIVE);
        long outOfStockProducts = productRepository.countByStatus(ProductStatus.OUT_OF_STOCK);
        long criticalStockCount = productRepository.countByStockLessThanEqual(5);

        long totalCategories = categoryRepository.count();
        long activeCategories = categoryRepository.countByActiveTrue();

        List<Object[]> priceStatsByCategory = productRepository.getPriceStatsByCategory();

        summary.put("totalProducts", totalProducts);
        summary.put("activeProducts", activeProducts);
        summary.put("inactiveProducts", inactiveProducts);
        summary.put("outOfStockProducts", outOfStockProducts);
        summary.put("criticalStockCount", criticalStockCount);
        summary.put("totalCategories", totalCategories);
        summary.put("activeCategories", activeCategories);
        summary.put("priceStatsByCategory", priceStatsByCategory);

        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil ringkasan dashboard", summary));
    }

    @GetMapping("/low-stock-alert")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLowStockAlert(
            @RequestParam(defaultValue = "10") int threshold) {
        
        var products = productRepository.findByStockLessThanEqual(threshold).stream()
                .map(p -> Map.of(
                        "id", p.getId(),
                        "name", p.getName(),
                        "sku", p.getSku() != null ? p.getSku() : "",
                        "stock", p.getStock()
                )).toList();

        Map<String, Object> data = new HashMap<>();
        data.put("threshold", threshold);
        data.put("count", products.size());
        data.put("products", products);

        return ResponseEntity.ok(ApiResponse.success("Berhasil mengambil data alert stok rendah", data));
    }
}
