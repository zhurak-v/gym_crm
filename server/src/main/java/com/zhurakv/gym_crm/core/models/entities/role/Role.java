package com.zhurakv.gym_crm.core.models.entities.role;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.permission.Permission;

import java.time.Instant;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;

public class Role extends AbstractEntity<Long> {

    private final String name;
    private Set<Permission> permissions;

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

    public Set<Permission> setPermissions(final Set<Permission> permissions) {
        this.permissions = permissions;
        return Collections.unmodifiableSet(this.permissions);
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof final Role role)) {
            return false;
        }

        return this.name.equals(role.name) &&
                this.permissions.equals(role.permissions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.permissions);
    }

}
