package com.smartcoffee.modules.recipe.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(schema = "recipe", name = "recipe_version_lines")
public class RecipeVersionLine {
    @Id
    @Column(name = "recipe_version_line_id")
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_version_id", nullable = false)
    private RecipeVersion recipe;
    @Column(name = "ingredient_id", nullable = false)
    private UUID ingredientId;
    @Column(name = "quantity_required_base", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantityRequiredBase;
    @Column(name = "wastage_percent", nullable = false, precision = 9, scale = 6)
    private BigDecimal wastagePercent;

    protected RecipeVersionLine() {
    }

    public UUID ingredientId() {
        return ingredientId;
    }

    public BigDecimal demand(int productQuantity) {
        return quantityRequiredBase.multiply(BigDecimal.valueOf(productQuantity))
                .multiply(BigDecimal.ONE.add(wastagePercent.movePointLeft(2)));
    }
}
