package com.zhurakv.gym_crm.core.repositories.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;

import java.util.Optional;

public interface MembershipPlanRepositoryReader<P extends MembershipPlan> extends RepositoryReader<Long, P> {
}
