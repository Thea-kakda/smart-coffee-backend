package com.smartcoffee.modules.catalog.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(schema="catalog", name="products")
public class Product {
    @Id @Column(name="product_id", nullable=false, updatable=false) private UUID id;
    @Column(name="product_code", nullable=false, unique=true, length=50) private String code;
    @Column(name="category_id", nullable=false) private UUID categoryId;
    @Column(name="product_name", nullable=false, length=150) private String name;
    @Column(columnDefinition="text") private String description;
    @Column(name="image_object_key") private String imageObjectKey;
    @Column(name="base_price", nullable=false, precision=14, scale=4) private BigDecimal basePrice;
    @Column(name="currency_code", nullable=false, length=3) private String currencyCode;
    @Column(name="preparation_minutes", nullable=false) private int preparationMinutes;
    @Column(name="tax_rate", nullable=false, precision=9, scale=6) private BigDecimal taxRate;
    @Column(nullable=false) private boolean customizable;
    @Column(nullable=false) private boolean active;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    @Version @Column(nullable=false) private long version;
    protected Product() {}
    public UUID id(){return id;} public String code(){return code;} public UUID categoryId(){return categoryId;} public String name(){return name;}
    public String description(){return description;} public String imageObjectKey(){return imageObjectKey;} public BigDecimal basePrice(){return basePrice;}
    public String currencyCode(){return currencyCode;} public int preparationMinutes(){return preparationMinutes;} public BigDecimal taxRate(){return taxRate;}
    public boolean customizable(){return customizable;} public boolean active(){return active;}
}
