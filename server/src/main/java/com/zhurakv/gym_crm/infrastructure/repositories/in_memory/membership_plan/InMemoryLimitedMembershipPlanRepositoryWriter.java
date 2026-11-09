package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.repositories.membership_plan.LimitedMembershipPlanRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemoryLimitedMembershipPlanRepositoryWriter
        extends InMemoryRepositoryWriter<Long, LimitedMembershipPlan>
        implements LimitedMembershipPlanRepositoryWriter {

    public InMemoryLimitedMembershipPlanRepositoryWriter() {
        super(Long.class, LimitedMembershipPlan.class);
    }

    @Override
    public LimitedMembershipPlan save(final LimitedMembershipPlan entity) {
        final Storage<Long, LimitedMembershipPlan> limitedStorage = this.storage();
        final Storage<Long, MembershipPlan> planStorage = this.storage(MembershipPlan.class);

        this.requireUnique(limitedStorage, entity.id());

        this.put(planStorage, entity);

        return this.put(limitedStorage, entity);
    }

    @Override
    public LimitedMembershipPlan update(final LimitedMembershipPlan entity) {
        final Storage<Long, LimitedMembershipPlan> limitedStorage = this.storage();
        final Storage<Long, MembershipPlan> planStorage = this.storage(MembershipPlan.class);

        this.requireExists(limitedStorage, entity.id());

        this.put(planStorage, entity);

        return this.put(limitedStorage, entity);
    }

    @Override
    public LimitedMembershipPlan delete(final Long id) {
        final Storage<Long, LimitedMembershipPlan> limitedStorage = this.storage();
        final Storage<Long, MembershipPlan> planStorage = this.storage(MembershipPlan.class);

        this.requireExists(limitedStorage, id);

        planStorage.remove(id);

        return limitedStorage.remove(id);
    }

}