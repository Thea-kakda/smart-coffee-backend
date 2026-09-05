package com.smartcoffee.modules.ordering.application;

import com.smartcoffee.common.exception.*;
import com.smartcoffee.modules.cart.api.SelectedCustomizationRequest;
import com.smartcoffee.modules.cart.application.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class JpaCheckoutCatalogAdapter implements CheckoutCatalogPort {
    private final CartCatalogGateway catalog;
    private final CartCustomizationValidator validator;

    public JpaCheckoutCatalogAdapter(CartCatalogGateway c, CartCustomizationValidator v) {
        catalog = c;
        validator = v;
    }

    public ValidatedItem validate(UUID store, UUID product, int qty, List<SelectedOption> opts) {
        var offer = catalog.product(store, product);
        if (!offer.available())
            throw new ConflictException("PRODUCT_UNAVAILABLE", "Product unavailable");
        var request = opts.stream().map(x -> new SelectedCustomizationRequest(x.groupId(), x.optionId(), x.quantity()))
                .toList();
        var values = validator.validate(catalog.groupRules(product), request);
        var mapped = values.stream().map(x -> new ValidatedOption(x.groupId(), x.optionId(), x.groupName(),
                x.optionName(), x.additionalPrice().divide(BigDecimal.valueOf(x.quantity())), x.quantity())).toList();
        var custom = values.stream().map(x -> x.additionalPrice())
            .reduce(BigDecimal.ZERO, (total, price) -> total.add(Objects.requireNonNull(price)));
        return new ValidatedItem(product, offer.productCode(), offer.productName(), "UNASSIGNED", offer.unitPrice(),
                custom, BigDecimal.ZERO, offer.currency(), mapped);
    }
}
