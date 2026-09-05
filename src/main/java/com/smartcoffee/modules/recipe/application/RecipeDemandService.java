package com.smartcoffee.modules.recipe.application;

import com.smartcoffee.common.exception.ResourceNotFoundException;
import com.smartcoffee.modules.recipe.persistence.RecipeVersionRepository;
import java.math.*;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecipeDemandService {
    public record ProductDemand(UUID productId, int quantity) {
    }

    private final RecipeVersionRepository recipes;

    public RecipeDemandService(RecipeVersionRepository r) {
        recipes = r;
    }

    @Transactional(readOnly = true)
    public Map<UUID, BigDecimal> calculate(List<ProductDemand> products) {
        Map<UUID, BigDecimal> out = new TreeMap<>();
        for (var p : products) {
            if (p.quantity() <= 0)
                throw new IllegalArgumentException("Product quantity must be positive");
            var recipe = recipes.active(p.productId(), Instant.now())
                    .orElseThrow(() -> new ResourceNotFoundException("Active recipe not found"));
            for (var line : recipe.lines())
                out.merge(line.ingredientId(), line.demand(p.quantity()).setScale(4, RoundingMode.CEILING),
                        BigDecimal::add);
        }
        return out;
    }
}
