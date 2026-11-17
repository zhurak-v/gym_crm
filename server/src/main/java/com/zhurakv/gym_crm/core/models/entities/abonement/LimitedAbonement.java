package com.zhurakv.gym_crm.core.models.entities.abonement;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;

import java.time.Instant;

public final class LimitedAbonement extends Abonement {

    private int remaining;

    public LimitedAbonement(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Trainee trainee,
            final LimitedMembershipPlan plan
    ) {
        super(id, createdAt, updatedAt, trainee, plan);
        this.remaining = plan.limit();
    }

    public LimitedAbonement(
            final Long id,
            final Trainee trainee,
            final LimitedMembershipPlan plan
    ) {
        super(id, trainee, plan);
        this.remaining = plan.limit();
    }

    @Override
    public boolean active() {
        return remaining > 0;
    }

    @Override
    public boolean use() {
        if (remaining > 0) {
            remaining--;
            return true;
        }
        return false;
    }
}
