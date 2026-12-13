package com.zhurakv.gym_crm.repositories.impl.seeders.trainee;

import com.zhurakv.gym_crm.repositories.impl.seeders.SeedLoader;
import com.zhurakv.gym_crm.repositories.impl.seeders.Seeder;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class TraineeSeeder implements Seeder {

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
    public String name() {
        return "trainee";
    }

    @Override
    public void seed(final String path) {
        this.seedLoader.loadSeeds(path, TraineeSeed.class)
                .stream()
                .map(this.traineeMapper::map)
                .forEach(this.traineeRepositoryWriter::save);
    }
}