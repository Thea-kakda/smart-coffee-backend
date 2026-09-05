package com.smartcoffee.modules.catalog.api;

import com.smartcoffee.common.api.ApiResponse;
import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.modules.catalog.application.StoreCatalogQueryService;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final StoreCatalogQueryService service;

    public ProductController(StoreCatalogQueryService service) {
        this.service = service;
    }

    @GetMapping("/{productId}")
    public ApiResponse<ProductDetailsResponse> details(@PathVariable UUID productId, @RequestParam UUID storeId) {
        return ApiResponse.ok(service.details(storeId, productId), CorrelationContext.requestId());
    }
}
