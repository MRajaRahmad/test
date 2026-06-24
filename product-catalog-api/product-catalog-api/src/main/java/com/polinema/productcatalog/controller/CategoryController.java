package com.polinema.productcatalog.controller;

import com.polinema.productcatalog.dto.request.CategoryRequest;
import com.polinema.productcatalog.dto.response.ApiResponse;
import com.polinema.productcatalog.dto.response.CategoryResponse;
import com.polinema.productcatalog.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean activeOnly) {
        List<CategoryResponse> categories = categoryService.findAll(keyword, activeOnly);
        return ResponseEntity.ok(ApiResponse.success("Daftar kategori berhasil diambil", categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> findById(@PathVariable Long id) {
        CategoryResponse category = categoryService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Detail kategori berhasil diambil", category));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/categories/" + category.getId()))
                .body(ApiResponse.success("Kategori berhasil dibuat", category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Kategori berhasil diperbarui", category));
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<ApiResponse<CategoryResponse>> toggleActive(@PathVariable Long id) {
        CategoryResponse category = categoryService.toggleActive(id);
        return ResponseEntity.ok(ApiResponse.success("Status aktif kategori berhasil diubah", category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Kategori berhasil dihapus", null));
    }
}
