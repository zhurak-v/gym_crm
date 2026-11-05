package com.zhurakv.gym_crm.core.models.entities.role;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.permission.Permission;

import java.time.Instant;
import java.util.Collections;
import java.util.Set;

public class Role extends AbstractEntity<Long> {

    private final String name;
    private final Set<Permission> permissions;

    public Role(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String name,
            final Set<Permission> permissions
    ) {
        super(id, createdAt, updatedAt);
        this.name = name;
        this.permissions = permissions;
    }

    public Role(
            final Long id,
            final String name,
            final Set<Permission> permissions
    ) {
        super(id);
        this.name = name;
        this.permissions = permissions;
    }

    public String name() {
        return this.name;
    }

    public Set<Permission> permissions() {
        return Collections.unmodifiableSet(this.permissions);
    }

}
