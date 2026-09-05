package com.smartcoffee.modules.catalog.api;
import java.math.BigDecimal;
import java.util.UUID;
public record ProductSummaryResponse(UUID productId,String productCode,UUID categoryId,String categoryName,String name,String description,String imageUrl,BigDecimal price,String currencyCode,boolean available,int preparationMinutes,boolean customizable) {}
