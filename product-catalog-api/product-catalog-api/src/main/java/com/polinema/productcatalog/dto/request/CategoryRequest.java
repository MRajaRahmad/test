package com.polinema.productcatalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "Nama kategori wajib diisi")
    @Size(min = 2, max = 100, message = "Nama kategori harus antara 2-100 karakter")
    private String name;

    @Size(max = 255, message = "Deskripsi maksimal 255 karakter")
    private String description;

    @Pattern(regexp = "^(https?://).+", message = "URL gambar harus valid (http/https)")
    private String imageUrl;
}
