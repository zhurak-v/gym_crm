package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainer;

import com.zhurakv.gym_crm.core.repositories.trainer.TrainerRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(8)
@Component
public final class TrainerSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/trainer/trainers.json";

    private final SeedLoader seedLoader;
    private final TrainerMapper trainerMapper;
    private final TrainerRepositoryWriter trainerRepositoryWriter;

    @Autowired
    public TrainerSeeder(
            final SeedLoader seedLoader,
            final TrainerMapper trainerMapper,
            final TrainerRepositoryWriter trainerRepositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.trainerMapper = trainerMapper;
        this.trainerRepositoryWriter = trainerRepositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, TrainerSeed.class)
                .stream()
                .map(this.trainerMapper::map)
                .forEach(this.trainerRepositoryWriter::save);
    }
}
