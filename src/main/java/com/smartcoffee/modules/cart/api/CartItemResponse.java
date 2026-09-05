package com.smartcoffee.modules.cart.api;

import java.math.BigDecimal;
import java.util.*;

public record CartItemResponse(UUID cartItemId, UUID productId, String productCode, String productName, int quantity,
        BigDecimal unitBasePrice, BigDecimal unitCustomizationPrice, BigDecimal lineTotal, String note,
        List<CartCustomizationResponse> customizations) {
}
