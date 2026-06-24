package com.polinema.productcatalog.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.polinema.productcatalog.model.entity.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String imageUrl;
    private ProductStatus status;
    private Long categoryId;
    private String categoryName;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    public String getStockLabel() {
        if (stock == null || stock == 0) return "HABIS";
        if (stock <= 5) return "KRITIS";
        if (stock <= 20) return "TERBATAS";
        return "TERSEDIA";
    }
}
