package com.zhurakv.gym_crm.repositories.impl.seeders.training;

import com.zhurakv.gym_crm.repositories.impl.seeders.SeedLoader;
import com.zhurakv.gym_crm.repositories.impl.seeders.Seeder;
import com.zhurakv.gym_crm.repositories.training.TrainingRepositoryWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class TrainingSeeder implements Seeder {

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
    public String name() {
        return "training";
    }

    @Override
    public void seed(final String path) {
        this.seedLoader.loadSeeds(path, TrainingSeed.class)
                .stream()
                .map(this.trainingMapper::map)
                .forEach(this.trainingRepositoryWriter::save);
    }
}