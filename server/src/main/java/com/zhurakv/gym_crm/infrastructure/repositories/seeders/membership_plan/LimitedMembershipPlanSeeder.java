package com.zhurakv.gym_crm.infrastructure.repositories.seeders.membership_plan;

import com.zhurakv.gym_crm.core.repositories.membership_plan.LimitedMembershipPlanRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(10)
@Component
public final class LimitedMembershipPlanSeeder implements Seeder {

    private static final String SEED_FILE_PATH =
            "classpath:seed/membership_plan/limited_membership_plans.json";

    private final SeedLoader seedLoader;
    private final LimitedMembershipPlanMapper planMapper;
    private final LimitedMembershipPlanRepositoryWriter repositoryWriter;

    @Autowired
    public LimitedMembershipPlanSeeder(
            final SeedLoader seedLoader,
            final LimitedMembershipPlanMapper planMapper,
            final LimitedMembershipPlanRepositoryWriter repositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.planMapper = planMapper;
        this.repositoryWriter = repositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, LimitedMembershipPlanSeed.class)
                .stream()
                .map(this.planMapper::map)
                .forEach(this.repositoryWriter::save);
    }

}
