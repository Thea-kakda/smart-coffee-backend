package com.smartcoffee.modules.catalog.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(schema="catalog", name="customization_options", uniqueConstraints=@UniqueConstraint(name="uk_option_group_code", columnNames={"group_id","option_code"}))
public class CustomizationOption {
    @Id @Column(name="option_id") private UUID id;
    @Column(name="group_id", nullable=false) private UUID groupId;
    @Column(name="option_code", nullable=false, length=50) private String code;
    @Column(name="option_name", nullable=false, length=100) private String name;
    @Column(name="additional_price", nullable=false, precision=14, scale=4) private BigDecimal additionalPrice;
    @Column(name="display_order", nullable=false) private int displayOrder;
    @Column(nullable=false) private boolean active;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    @Version @Column(nullable=false) private long version;
    protected CustomizationOption() {}
    public UUID id(){return id;} public UUID groupId(){return groupId;} public String code(){return code;} public String name(){return name;}
    public BigDecimal additionalPrice(){return additionalPrice;} public int displayOrder(){return displayOrder;} public boolean active(){return active;}
}
