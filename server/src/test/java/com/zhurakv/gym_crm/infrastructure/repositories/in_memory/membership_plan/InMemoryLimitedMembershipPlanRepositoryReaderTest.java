package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.limitedPlan;

class InMemoryLimitedMembershipPlanRepositoryReaderTest
        extends InMemoryRepositoryReaderContract<LimitedMembershipPlan> {

    private final InMemoryLimitedMembershipPlanRepositoryReader reader =
            new InMemoryLimitedMembershipPlanRepositoryReader();
    private final InMemoryLimitedMembershipPlanRepositoryWriter writer =
            new InMemoryLimitedMembershipPlanRepositoryWriter();

    @Override
    protected RepositoryReader<Long, LimitedMembershipPlan> reader() {
        return this.reader;
    }

    @Override
    protected Class<LimitedMembershipPlan> expectedEntityType() {
        return LimitedMembershipPlan.class;
    }

    @Override
    protected LimitedMembershipPlan newEntity(final long id) {
        return limitedPlan(id);
    }

    @Override
    protected void persist(final LimitedMembershipPlan entity) {
        this.writer.save(entity);
    }

}
