package com.zhurakv.gym_crm.core.models.entities.membership_plan;

import com.zhurakv.gym_crm.core.models.money.Money;

import java.time.Instant;

public final class LimitedMembershipPlan extends MembershipPlan {

    private int limit;

    public LimitedMembershipPlan(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String name,
            final String description,
            final Money price,
            final int limit
    ) {
        super(id, createdAt, updatedAt, name, description, price);
        this.limit = limit;
    }

    public LimitedMembershipPlan(
            final Long id,
            final String name,
            final String description,
            final Money price,
            final int limit
    ) {
        super(id, name, description, price);
        this.limit = limit;
    }

    public int limit() {
        return this.limit;
    }

    public int setLimit(final int limit) {
        this.limit = limit;
        return this.limit;
    }

}
