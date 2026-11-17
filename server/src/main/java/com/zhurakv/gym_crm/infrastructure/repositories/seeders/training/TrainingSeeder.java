package com.zhurakv.gym_crm.infrastructure.repositories.seeders.training;

import com.zhurakv.gym_crm.core.repositories.training.TrainingRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(12)
@Component
public final class TrainingSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/training/trainings.json";

    private final SeedLoader seedLoader;
    private final TrainingMapper trainingMapper;
    private final TrainingRepositoryWriter trainingRepositoryWriter;

    @Autowired
    public TrainingSeeder(
            final SeedLoader seedLoader,
            final TrainingMapper trainingMapper,
            final TrainingRepositoryWriter trainingRepositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.trainingMapper = trainingMapper;
        this.trainingRepositoryWriter = trainingRepositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, TrainingSeed.class)
                .stream()
                .map(this.trainingMapper::map)
                .forEach(this.trainingRepositoryWriter::save);
    }
}
