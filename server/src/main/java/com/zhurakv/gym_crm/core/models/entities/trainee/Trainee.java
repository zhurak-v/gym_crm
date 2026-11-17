package com.zhurakv.gym_crm.core.models.entities.trainee;

import com.zhurakv.gym_crm.core.models.entities.AbstractEntity;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;

public class Trainee extends AbstractEntity<Long> {

    private final User user;

    public Trainee(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final User user
    ) {
        super(id, createdAt, updatedAt);
        this.user = user;
    }

    public Trainee(
            final Long id,
            final User user
    ) {
        super(id);
        this.user = user;
    }

    public User user() {
        return this.user;
    }

}