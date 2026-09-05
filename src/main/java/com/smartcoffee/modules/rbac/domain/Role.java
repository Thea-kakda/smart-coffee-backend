package com.smartcoffee.modules.rbac.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(schema = "identity", name = "roles")
public class Role {
    @Id
    @Column(name = "role_id")
    private UUID id;
    @Column(name = "role_code", nullable = false, unique = true)
    private String code;
    @Column(name = "role_name", nullable = false)
    private String name;

    protected Role() {
    }

    public UUID id() {
        return id;
    }

    public String code() {
        return code;
    }
}
