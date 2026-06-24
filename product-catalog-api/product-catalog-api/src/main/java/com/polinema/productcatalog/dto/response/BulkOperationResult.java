package com.polinema.productcatalog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkOperationResult {
    private int totalRequested;
    private int succeeded;
    private int failed;
    private List<Long> successIds;
    private Map<Long, String> errorMessages;
}
