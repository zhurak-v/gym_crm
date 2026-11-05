package com.zhurakv.gym_crm.core.models.entities.membership_plan;

import java.math.BigDecimal;
import java.time.Instant;

public class LimitedMembershipPlan extends MembershipPlan {

    private Integer limit;

    protected LimitedMembershipPlan(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String name,
            final String description,
            final BigDecimal price,
            final boolean active
    ) {
        super(id, createdAt, updatedAt, name, description, price, active);
    }

    protected LimitedMembershipPlan(
            final Long id,
            final String name,
            final String description,
            final BigDecimal price,
            final boolean active
    ) {
        super(id, name, description, price, active);
    }

    public Integer limit() {
        return this.limit;
    }

    public Integer setLimit(final Integer limit) {
        this.limit = limit;
        return this.limit;
    }

}
