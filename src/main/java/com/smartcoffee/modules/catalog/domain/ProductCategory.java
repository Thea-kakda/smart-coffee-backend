package com.smartcoffee.modules.catalog.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(schema="catalog", name="product_categories")
public class ProductCategory {
    @Id @Column(name="category_id", nullable=false, updatable=false) private UUID id;
    @Column(name="parent_category_id") private UUID parentCategoryId;
    @Column(name="category_code", nullable=false, unique=true, length=50) private String code;
    @Column(name="category_name", nullable=false, length=100) private String name;
    @Column(columnDefinition="text") private String description;
    @Column(name="image_object_key") private String imageObjectKey;
    @Column(name="display_order", nullable=false) private int displayOrder;
    @Column(nullable=false) private boolean active;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    @Version @Column(nullable=false) private long version;
    protected ProductCategory() {}
    public UUID id(){return id;} public UUID parentCategoryId(){return parentCategoryId;} public String code(){return code;}
    public String name(){return name;} public String description(){return description;} public String imageObjectKey(){return imageObjectKey;}
    public int displayOrder(){return displayOrder;} public boolean active(){return active;}
}
