package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;

import java.util.List;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.limitedPlan;

class InMemoryLimitedMembershipPlanRepositoryWriterTest
        extends InMemoryRepositoryWriterContract<LimitedMembershipPlan> {

    private final InMemoryLimitedMembershipPlanRepositoryWriter writer =
            new InMemoryLimitedMembershipPlanRepositoryWriter();
    private final InMemoryLimitedMembershipPlanRepositoryReader reader =
            new InMemoryLimitedMembershipPlanRepositoryReader();

    @Override
    protected RepositoryWriter<Long, LimitedMembershipPlan> writer() {
        return this.writer;
    }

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
    protected List<RepositoryReader<Long, ?>> parentReaders() {
        return List.of(new InMemoryMembershipPlanRepositoryReader<>(MembershipPlan.class));
    }

}
