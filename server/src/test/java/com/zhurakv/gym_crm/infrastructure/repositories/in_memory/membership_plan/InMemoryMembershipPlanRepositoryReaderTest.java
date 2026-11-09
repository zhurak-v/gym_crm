package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.limitedPlan;

/**
 * {@code MembershipPlan} is abstract, so its storage is populated through concrete plan writers.
 */
class InMemoryMembershipPlanRepositoryReaderTest extends InMemoryRepositoryReaderContract<MembershipPlan> {

    private final InMemoryMembershipPlanRepositoryReader<MembershipPlan> reader =
            new InMemoryMembershipPlanRepositoryReader<>(MembershipPlan.class);
    private final InMemoryLimitedMembershipPlanRepositoryWriter limitedWriter =
            new InMemoryLimitedMembershipPlanRepositoryWriter();

    @Override
    protected RepositoryReader<Long, MembershipPlan> reader() {
        return this.reader;
    }

    @Override
    protected Class<MembershipPlan> expectedEntityType() {
        return MembershipPlan.class;
    }

    @Override
    protected MembershipPlan newEntity(final long id) {
        return limitedPlan(id);
    }

    @Override
    protected void persist(final MembershipPlan entity) {
        this.limitedWriter.save((LimitedMembershipPlan) entity);
    }

}
