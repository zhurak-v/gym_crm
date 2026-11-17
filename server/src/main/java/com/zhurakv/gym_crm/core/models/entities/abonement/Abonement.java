package com.zhurakv.gym_crm.core.models.entities.abonement;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;

import java.time.Instant;

public abstract class Abonement extends AbstractEntity<Long> {

    private final Trainee trainee;
    private final MembershipPlan plan;

    protected Abonement(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Trainee trainee,
            final MembershipPlan plan
    ) {
        super(id, createdAt, updatedAt);
        this.trainee = trainee;
        this.plan = plan;
    }

    protected Abonement(
            final Long id,
            final Trainee trainee,
            final MembershipPlan plan
    ) {
        super(id);
        this.trainee = trainee;
        this.plan = plan;
    }

    public Trainee trainee() {
        return this.trainee;
    }

    public MembershipPlan plan() {
        return this.plan;
    }

    public abstract boolean active();

    public abstract boolean use();

}
