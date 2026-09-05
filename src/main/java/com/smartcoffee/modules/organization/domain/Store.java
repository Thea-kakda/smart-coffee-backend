package com.smartcoffee.modules.organization.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "organization", name = "stores")
public class Store {
    @Id @Column(name = "store_id", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "store_code", nullable = false, unique = true, length = 30)
    private String code;
    @Column(name = "store_name", nullable = false, length = 150)
    private String name;
    @Column(nullable = false, columnDefinition = "text")
    private String address;
    @Column(length = 30)
    private String phone;
    @Column(nullable = false, length = 64)
    private String timezone;
    @Column(name = "default_currency", nullable = false, length = 3)
    private String defaultCurrency;
    @Column(name = "default_language", nullable = false, length = 10)
    private String defaultLanguage;
    @Column(nullable = false)
    private boolean active;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version @Column(nullable = false)
    private long version;

    protected Store() {}

    public UUID id() { return id; }
    public String code() { return code; }
    public String name() { return name; }
    public String address() { return address; }
    public String phone() { return phone; }
    public String timezone() { return timezone; }
    public String defaultCurrency() { return defaultCurrency; }
    public String defaultLanguage() { return defaultLanguage; }
    public boolean active() { return active; }
}
