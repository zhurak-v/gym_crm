package com.zhurakv.gym_crm.core.models.entities.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;

import java.math.BigDecimal;
import java.time.Instant;

public abstract class MembershipPlan extends AbstractEntity<Long> {

    private String name;
    private String description;
    private BigDecimal price;

    protected MembershipPlan(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String name,
            final String description,
            final BigDecimal price
    ) {
        super(id, createdAt, updatedAt);
        this.name = name;
        this.description = description;
        this.price = price;
    }

    protected MembershipPlan(
            final Long id,
            final String name,
            final String description,
            final BigDecimal price
    ) {
        super(id);
        this.name = name;
        this.description = description;
        this.price = price;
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

    public abstract boolean active();

    public abstract boolean use();

}
