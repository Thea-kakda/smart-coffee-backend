package com.smartcoffee.modules.inventory.persistence;

import com.smartcoffee.modules.inventory.domain.Ingredient;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {
    Optional<Ingredient> findByIdAndActiveTrue(UUID id);
}
