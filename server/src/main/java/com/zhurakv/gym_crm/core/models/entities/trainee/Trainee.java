package com.zhurakv.gym_crm.core.models.entities.trainee;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.entities.user.User;

import java.time.Instant;
import java.util.Set;

public class Trainee extends User {

    private final MembershipPlan plan;

    public Trainee(
            final Long id,
            final Instant createdAt,
            final Instant updatedAt,
            final Set<Role> roles,
            final MembershipPlan plan
    ) {
        super(id, createdAt, updatedAt, roles);
        this.plan = plan;
    }

    public Trainee(
            final Long id,
            final Set<Role> roles,
            final MembershipPlan plan
    ) {
        super(id, roles);
        this.plan = plan;
    }

    public MembershipPlan plan() {
        return this.plan;
    }

}
