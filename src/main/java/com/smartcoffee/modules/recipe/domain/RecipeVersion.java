package com.smartcoffee.modules.recipe.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(schema = "recipe", name = "recipe_versions")
public class RecipeVersion {
    @Id
    @Column(name = "recipe_version_id")
    private UUID id;
    @Column(name = "product_id", nullable = false)
    private UUID productId;
    @Column(name = "version_number", nullable = false)
    private int versionNumber;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecipeStatus status;
    @Column(name = "effective_from", nullable = false)
    private Instant effectiveFrom;
    @Column(name = "effective_to")
    private Instant effectiveTo;
    @OneToMany(mappedBy = "recipe", fetch = FetchType.LAZY)
    private List<RecipeVersionLine> lines = new ArrayList<>();

    protected RecipeVersion() {
    }

    public UUID id() {
        return id;
    }

    public UUID productId() {
        return productId;
    }

    public List<RecipeVersionLine> lines() {
        return List.copyOf(lines);
    }
}
