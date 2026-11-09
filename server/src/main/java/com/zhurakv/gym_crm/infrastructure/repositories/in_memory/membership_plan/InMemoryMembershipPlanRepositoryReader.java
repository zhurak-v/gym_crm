package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.repositories.membership_plan.MembershipPlanRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;

public class InMemoryMembershipPlanRepositoryReader<P extends MembershipPlan>
        extends InMemoryRepositoryReader<Long, P>
        implements MembershipPlanRepositoryReader<P> {

    public InMemoryMembershipPlanRepositoryReader(
            final Class<P> entityType
    ) {
        super(Long.class, entityType);
    }

}