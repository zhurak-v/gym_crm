package com.zhurakv.gym_crm.core.models.entities.membership_plan;

import java.math.BigDecimal;
import java.time.Instant;

public class LimitedMembershipPlan extends MembershipPlan {

    private int remaining;

    public LimitedMembershipPlan(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final String name,
            final String description,
            final BigDecimal price,
            final int remaining
    ) {
        super(id, createdAt, updatedAt, name, description, price);
        this.remaining = remaining;
    }

    public LimitedMembershipPlan(
            final Long id,
            final String name,
            final String description,
            final BigDecimal price,
            final int remaining
    ) {
        super(id, name, description, price);
        this.remaining = remaining;
    }

    public int remaining() {
        return this.remaining;
    }

    public int setRemaining(final int remaining) {
        this.remaining = remaining;
        return this.remaining;
    }

    @Override
    public boolean active() {
        return this.remaining > 0;
    }

    @Override
    public boolean use() {
        if (this.active()) {
            this.remaining -= 1;
            return true;
        }
        return false;
    }

}
