package com.smartcoffee.modules.ordering.application;

import java.math.BigDecimal;
import java.util.*;

public interface CheckoutCatalogPort {
    ValidatedItem validate(UUID storeId, UUID productId, int quantity, List<SelectedOption> options);

    record SelectedOption(UUID groupId, UUID optionId, int quantity) {
    }

    record ValidatedOption(UUID groupId, UUID optionId, String groupName, String optionName, BigDecimal price,
            int quantity) {
    }

    record ValidatedItem(UUID productId, String code, String name, String stationCode, BigDecimal basePrice,
            BigDecimal customizationPrice, BigDecimal taxRate, String currency, List<ValidatedOption> options) {
    }
}
