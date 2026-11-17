package com.zhurakv.gym_crm.infrastructure.repositories.seeders.abonement;

import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public final class AbonementSeedLoader {

    private static final String SEED_FILE_PATH =
            "classpath:seed/abonement/abonements.json";

    private final SeedLoader seedLoader;
    private final Map<Long, AbonementSeed> seeds;

    @Autowired
    public AbonementSeedLoader(final SeedLoader seedLoader) {
        this.seedLoader = seedLoader;
        this.seeds = new HashMap<>();
        this.init(this.seeds);
    }

    private void init(final Map<Long, AbonementSeed> seeds) {
        final List<AbonementSeed> loadedSeeds =
                this.seedLoader.loadSeeds(SEED_FILE_PATH, AbonementSeed.class);
        for (final AbonementSeed seed : loadedSeeds) {
            seeds.put(seed.id(), seed);
        }
    }

    public AbonementSeed seed(final Long id) {
        return Objects.requireNonNull(this.seeds.get(id), "Abonement seed not found for id: " + id);
    }

}
