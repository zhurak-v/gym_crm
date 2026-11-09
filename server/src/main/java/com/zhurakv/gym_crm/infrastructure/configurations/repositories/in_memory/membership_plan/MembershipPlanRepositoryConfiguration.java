package com.zhurakv.gym_crm.infrastructure.configurations.repositories.in_memory.membership_plan;

import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.repositories.membership_plan.MembershipPlanRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.membership_plan.InMemoryMembershipPlanRepositoryReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MembershipPlanRepositoryConfiguration {

    public MembershipPlanRepositoryConfiguration() {}

    @Bean
    public MembershipPlanRepositoryReader<MembershipPlan> inMemoryMembershipPlanRepositoryReader() {
        return new InMemoryMembershipPlanRepositoryReader<>(MembershipPlan.class);
    }

}
