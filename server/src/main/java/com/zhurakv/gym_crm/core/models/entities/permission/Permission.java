package com.zhurakv.gym_crm.core.models.entities.permission;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;

import java.time.Instant;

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

}
