package com.zhurakv.gym_crm.core.models.entities.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;

import java.math.BigDecimal;
import java.time.Instant;

public class MembershipPlan extends AbstractEntity<Long> {

    private String name;
    private String description;
    private BigDecimal price;

    private boolean active;

    protected MembershipPlan(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String name,
            final String description,
            final BigDecimal price,
            final boolean active
    ) {
        super(id, createdAt, updatedAt);
        this.name = name;
        this.description = description;
        this.price = price;
        this.active = active;
    }

    protected MembershipPlan(
            final Long id,
            final String name,
            final String description,
            final BigDecimal price,
            final boolean active
    ) {
        super(id);
        this.name = name;
        this.description = description;
        this.price = price;
        this.active = active;
    }

    public String name() {
        return this.name;
    }

    public String setName(final String name) {
        this.name = name;
        return this.name;
    }

    public String description() {
        return this.description;
    }

    public String setDescription(final String description) {
        this.description = description;
        return this.description;
    }

    public BigDecimal price() {
        return this.price;
    }

    public BigDecimal setPrice(final BigDecimal price) {
        this.price = price;
        return this.price;
    }

    public boolean active() {
        return this.active;
    }

    public boolean setActive(final boolean active) {
        this.active = active;
        return this.active;
    }

}
