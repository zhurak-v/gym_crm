package com.zhurakv.gym_crm.infrastructure.repositories.seeders.abonement;

import com.zhurakv.gym_crm.core.repositories.abonement.LimitedAbonementRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(11)
@Component
public final class LimitedAbonementSeeder implements Seeder {

    private static final String SEED_FILE_PATH =
            "classpath:seed/abonement/limited_abonements.json";

    private final SeedLoader seedLoader;
    private final LimitedAbonementMapper abonementMapper;
    private final LimitedAbonementRepositoryWriter repositoryWriter;

    @Autowired
    public LimitedAbonementSeeder(
            final SeedLoader seedLoader,
            final LimitedAbonementMapper abonementMapper,
            final LimitedAbonementRepositoryWriter repositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.abonementMapper = abonementMapper;
        this.repositoryWriter = repositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, LimitedAbonementSeed.class)
                .stream()
                .map(this.abonementMapper::map)
                .forEach(this.repositoryWriter::save);
    }
}
