package com.smartcoffee.modules.catalog.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(schema="catalog", name="customization_groups")
public class CustomizationGroup {
    @Id @Column(name="group_id") private UUID id;
    @Column(name="group_code", nullable=false, unique=true, length=50) private String code;
    @Column(name="group_name", nullable=false, length=100) private String name;
    @Enumerated(EnumType.STRING) @Column(name="selection_type", nullable=false, length=20) private SelectionType selectionType;
    @Column(name="minimum_selections", nullable=false) private int minimumSelections;
    @Column(name="maximum_selections") private Integer maximumSelections;
    @Column(name="display_order", nullable=false) private int displayOrder;
    @Column(nullable=false) private boolean active;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    @Version @Column(nullable=false) private long version;
    protected CustomizationGroup() {}
    public UUID id(){return id;} public String code(){return code;} public String name(){return name;} public SelectionType selectionType(){return selectionType;}
    public int minimumSelections(){return minimumSelections;} public Integer maximumSelections(){return maximumSelections;} public int displayOrder(){return displayOrder;}
}
