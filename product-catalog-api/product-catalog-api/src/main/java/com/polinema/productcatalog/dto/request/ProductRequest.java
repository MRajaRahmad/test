package com.polinema.productcatalog.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "Nama produk tidak boleh kosong")
    @Size(min = 3, max = 200, message = "Nama produk harus berukuran antara 3 sampai 200 karakter")
    private String name;

    @Pattern(regexp = "^[A-Z0-9\\-]{3,30}$", message = "SKU harus berupa 3-30 karakter alfanumerik kapital atau tanda hubung (-)")
    private String sku;

    @Size(max = 2000, message = "Deskripsi maksimal 2000 karakter")
    private String description;

    @NotNull(message = "Harga tidak boleh kosong")
    @DecimalMin(value = "0.01", message = "Harga minimal adalah 0.01")
    private BigDecimal price;

    @NotNull(message = "Stok tidak boleh kosong")
    @Min(value = 0, message = "Stok minimal adalah 0")
    @Max(value = 99999, message = "Stok maksimal adalah 99999")
    private Integer stock;

    @Pattern(regexp = "^(https?://).+", message = "Image URL harus menggunakan protokol http:// atau https://")
    private String imageUrl;

    @NotNull(message = "Kategori ID tidak boleh kosong")
    @Positive(message = "Kategori ID harus bernilai positif")
    private Long categoryId;
}
