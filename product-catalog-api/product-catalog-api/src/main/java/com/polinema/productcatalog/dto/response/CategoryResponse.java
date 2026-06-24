package com.polinema.productcatalog.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Boolean active;
    private Long productCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
