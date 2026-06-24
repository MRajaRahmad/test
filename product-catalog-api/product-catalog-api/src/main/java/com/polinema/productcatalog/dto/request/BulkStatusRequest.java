package com.polinema.productcatalog.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkStatusRequest {
    @NotEmpty(message = "Product IDs cannot be empty")
    private List<Long> productIds;

    @NotNull(message = "Status cannot be null")
    private String status;

    private String reason;
}
