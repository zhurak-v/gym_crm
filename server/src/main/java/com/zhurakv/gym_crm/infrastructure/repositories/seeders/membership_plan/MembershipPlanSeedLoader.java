package com.zhurakv.gym_crm.infrastructure.repositories.seeders.membership_plan;

import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public final class MembershipPlanSeedLoader {

    private static final String SEED_FILE_PATH =
            "classpath:seed/membership_plan/membership_plans.json";

    private final SeedLoader seedLoader;
    private final Map<Long, MembershipPlanSeed> seeds;

    @Autowired
    public MembershipPlanSeedLoader(final SeedLoader seedLoader) {
        this.seedLoader = seedLoader;
        this.seeds = new HashMap<>();
        this.init(this.seeds);
    }

    private void init(final Map<Long, MembershipPlanSeed> seeds) {
        final List<MembershipPlanSeed> loadedSeeds =
                this.seedLoader.loadSeeds(SEED_FILE_PATH, MembershipPlanSeed.class);
        for (final MembershipPlanSeed seed : loadedSeeds) {
            seeds.put(seed.id(), seed);
        }
    }

    public MembershipPlanSeed seed(final Long id) {
        return Objects.requireNonNull(this.seeds.get(id), "Membership plan seed not found for id: " + id);
    }

}
