package com.zhurakv.gym_crm.core.models.entities.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.money.Money;

import java.time.Instant;

public abstract class MembershipPlan extends AbstractEntity<Long> {

    private String name;
    private String description;
    private Money price;

    protected MembershipPlan(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String name,
            final String description,
            final Money price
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
            final Money price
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

    public Money price() {
        return this.price;
    }

    public Money setPrice(final Money price) {
        this.price = price;
        return this.price;
    }

}
