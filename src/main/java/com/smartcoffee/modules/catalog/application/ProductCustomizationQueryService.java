package com.smartcoffee.modules.catalog.application;

import com.smartcoffee.modules.catalog.api.*;
import com.smartcoffee.modules.catalog.persistence.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductCustomizationQueryService {
    private final CustomizationGroupRepository groups;
    private final CustomizationOptionRepository options;

    public ProductCustomizationQueryService(CustomizationGroupRepository groups,
            CustomizationOptionRepository options) {
        this.groups = groups;
        this.options = options;
    }

    @Transactional(readOnly = true)
    public List<CustomizationGroupResponse> forProduct(UUID productId) {
        return groups.findForProduct(productId).stream().map(g -> {
            var opts = options.findByGroupIdAndActiveTrueOrderByDisplayOrderAscNameAsc(g.id()).stream().map(
                    o -> new CustomizationOptionResponse(o.id(), o.code(), o.name(), o.additionalPrice(), o.active()))
                    .toList();
            return new CustomizationGroupResponse(g.id(), g.code(), g.name(), g.selectionType().name(),
                    g.minimumSelections() > 0, g.minimumSelections(), g.maximumSelections(), opts);
        }).toList();
    }
}
