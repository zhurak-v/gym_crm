package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.repositories.membership_plan.LimitedMembershipPlanRepositoryReader;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryLimitedMembershipPlanRepositoryReader
        extends InMemoryMembershipPlanRepositoryReader<LimitedMembershipPlan>
        implements LimitedMembershipPlanRepositoryReader {

    public InMemoryLimitedMembershipPlanRepositoryReader() {
        super(LimitedMembershipPlan.class);
    }

}