package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainee;

import com.zhurakv.gym_crm.core.repositories.trainee.TraineeRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.SeedLoader;
import com.zhurakv.gym_crm.infrastructure.repositories.seeders.Seeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(9)
@Component
public final class TraineeSeeder implements Seeder {

    private static final String SEED_FILE_PATH = "classpath:seed/trainee/trainees.json";

    private final SeedLoader seedLoader;
    private final TraineeMapper traineeMapper;
    private final TraineeRepositoryWriter traineeRepositoryWriter;

    @Autowired
    public TraineeSeeder(
            final SeedLoader seedLoader,
            final TraineeMapper traineeMapper,
            final TraineeRepositoryWriter traineeRepositoryWriter
    ) {
        this.seedLoader = seedLoader;
        this.traineeMapper = traineeMapper;
        this.traineeRepositoryWriter = traineeRepositoryWriter;
    }

    @Override
    public void seed() {
        this.seedLoader.loadSeeds(SEED_FILE_PATH, TraineeSeed.class)
                .stream()
                .map(this.traineeMapper::map)
                .forEach(this.traineeRepositoryWriter::save);
    }
}
