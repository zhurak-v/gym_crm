package com.zhurakv.gym_crm.infrastructure.repositories.seeders.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class LimitedMembershipPlanMapper implements Mapper<LimitedMembershipPlanSeed, LimitedMembershipPlan> {

    private final MembershipPlanSeedLoader loader;

    @Autowired
    public LimitedMembershipPlanMapper(final MembershipPlanSeedLoader loader) {
        this.loader = loader;
    }

    @Override
    public LimitedMembershipPlan map(final LimitedMembershipPlanSeed seed) {
        final MembershipPlanSeed membershipPlanSeed = this.loader.seed(seed.id());
        return new LimitedMembershipPlan(
                membershipPlanSeed.id(),
                membershipPlanSeed.createdAt(),
                membershipPlanSeed.updatedAt(),
                membershipPlanSeed.name(),
                membershipPlanSeed.description(),
                membershipPlanSeed.price(),
                seed.limit()
        );
    }

}
