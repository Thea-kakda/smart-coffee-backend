package com.smartcoffee.modules.ordering.api;

import java.math.BigDecimal;
import java.util.*;

public record OrderItemResponse(UUID orderItemId, UUID productId, String productName, int quantity,
        BigDecimal lineTotal, List<String> customizations) {
}
