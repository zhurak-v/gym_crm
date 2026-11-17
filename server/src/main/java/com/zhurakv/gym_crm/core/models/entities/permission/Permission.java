package com.zhurakv.gym_crm.core.models.entities.permission;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;

import java.time.Instant;
import java.util.Objects;

public class Permission extends AbstractEntity<Long> {

    private final String service;
    private final String action;

    public Permission(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String service,
            final String action
    ) {
        super(id, createdAt, updatedAt);
        this.service = service;
        this.action = action;
    }

    public Permission(
            final Long id,
            final String service,
            final String action
    ) {
        super(id);
        this.service = service;
        this.action = action;
    }

    public String service() {
        return this.service;
    }

    public String action() {
        return this.action;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof final Permission permission)) {
            return false;
        }

        return this.service.equals(permission.service)
                && this.action.equals(permission.action);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.service, this.action);
    }

}
