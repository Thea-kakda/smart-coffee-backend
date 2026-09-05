package com.smartcoffee.modules.recipe.persistence;

import com.smartcoffee.modules.recipe.domain.RecipeVersion;
import java.time.Instant;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RecipeVersionRepository extends JpaRepository<RecipeVersion, UUID> {
    @EntityGraph(attributePaths = "lines")
    @Query("select r from RecipeVersion r where r.productId=:p and r.status='ACTIVE' and r.effectiveFrom<=:now and (r.effectiveTo is null or r.effectiveTo>:now)")
    Optional<RecipeVersion> active(@Param("p") UUID product, @Param("now") Instant now);
}
