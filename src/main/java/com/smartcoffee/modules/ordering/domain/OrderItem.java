package com.smartcoffee.modules.ordering.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(schema = "ordering", name = "order_items")
public class OrderItem {

    @Id
    @Column(name = "order_item_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "recipe_version_id")
    private UUID recipeVersionId;

    @Column(name = "station_code")
    private String stationCode;

    @Column(name = "product_code_snapshot", nullable = false)
    private String productCode;

    @Column(name = "product_name_snapshot", nullable = false)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(
            name = "unit_base_price",
            nullable = false,
            precision = 14,
            scale = 4
    )
    private BigDecimal unitBasePrice;

    @Column(
            name = "unit_customization_price",
            nullable = false,
            precision = 14,
            scale = 4
    )
    private BigDecimal unitCustomizationPrice;

    @Column(
            name = "line_discount_amount",
            nullable = false,
            precision = 14,
            scale = 4
    )
    private BigDecimal lineDiscount;

    @Column(
            name = "line_tax_amount",
            nullable = false,
            precision = 14,
            scale = 4
    )
    private BigDecimal lineTax;

    @Column(
            name = "line_total",
            nullable = false,
            precision = 14,
            scale = 4
    )
    private BigDecimal lineTotal;

    @Column(length = 500)
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(
            mappedBy = "orderItem",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItemCustomization> customizations =
            new ArrayList<>();

    protected OrderItem() {
    }

    public OrderItem(
            UUID product,
            UUID recipe,
            String station,
            String code,
            String name,
            int qty,
            BigDecimal base,
            BigDecimal custom,
            BigDecimal tax,
            BigDecimal total,
            String note,
            List<OrderItemCustomization> values) {

        id = UUID.randomUUID();
        productId = product;
        recipeVersionId = recipe;
        stationCode = station;
        productCode = code;
        productName = name;
        quantity = qty;
        unitBasePrice = base;
        unitCustomizationPrice = custom;
        lineDiscount = BigDecimal.ZERO;
        lineTax = tax;
        lineTotal = total;
        this.note = note;
        createdAt = Instant.now();

        values.forEach(value -> {
            value.attach(this);
            customizations.add(value);
        });
    }

    void attach(Order order) {
        this.order = order;
    }

    public UUID id() {
        return id;
    }

    public UUID productId() {
        return productId;
    }

    public UUID recipeVersionId() {
        return recipeVersionId;
    }

    public String stationCode() {
        return stationCode;
    }

    public String productCode() {
        return productCode;
    }

    public String productName() {
        return productName;
    }

    public int quantity() {
        return quantity;
    }

    public BigDecimal unitBasePrice() {
        return unitBasePrice;
    }

    public BigDecimal unitCustomizationPrice() {
        return unitCustomizationPrice;
    }

    public BigDecimal lineDiscount() {
        return lineDiscount;
    }

    public BigDecimal lineTax() {
        return lineTax;
    }

    public BigDecimal lineTotal() {
        return lineTotal;
    }

    public String note() {
        return note;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public List<OrderItemCustomization> customizations() {
        return List.copyOf(customizations);
    }
}