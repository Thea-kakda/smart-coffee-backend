package com.smartcoffee.modules.catalog.domain;
import jakarta.persistence.*;
@Entity
@Table(schema="catalog", name="product_customization_groups")
public class ProductCustomizationGroup {
    @EmbeddedId private ProductCustomizationGroupId id;
    @Column(nullable=false) private boolean required;
    @Column(name="display_order", nullable=false) private int displayOrder;
    protected ProductCustomizationGroup() {}
    public ProductCustomizationGroupId id(){return id;} public boolean required(){return required;} public int displayOrder(){return displayOrder;}
}
