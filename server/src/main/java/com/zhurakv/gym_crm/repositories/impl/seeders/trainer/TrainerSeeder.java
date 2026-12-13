package com.zhurakv.gym_crm.repositories.impl.seeders.trainer;

import com.zhurakv.gym_crm.repositories.impl.seeders.SeedLoader;
import com.zhurakv.gym_crm.repositories.impl.seeders.Seeder;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class TrainerSeeder implements Seeder {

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
    public String name() {
        return "trainer";
    }

    @Override
    public void seed(final String path) {
        this.seedLoader.loadSeeds(path, TrainerSeed.class)
                .stream()
                .map(this.trainerMapper::map)
                .forEach(this.trainerRepositoryWriter::save);
    }
}