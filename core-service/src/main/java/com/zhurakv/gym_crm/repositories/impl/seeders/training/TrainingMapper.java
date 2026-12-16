package com.zhurakv.gym_crm.repositories.impl.seeders.training;

import com.zhurakv.gym_crm.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.repositories.trainee.TraineeRepositoryReader;
import com.zhurakv.gym_crm.repositories.trainer.TrainerRepositoryReader;
import com.zhurakv.gym_crm.services.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public final class TrainingMapper implements Mapper<TrainingSeed, Training> {

    private final TrainerRepositoryReader trainerRepositoryReader;
    private final TraineeRepositoryReader traineeRepositoryReader;

    @Autowired
    public TrainingMapper(
            final TrainerRepositoryReader trainerRepositoryReader,
            final TraineeRepositoryReader traineeRepositoryReader
    ) {
        this.trainerRepositoryReader = trainerRepositoryReader;
        this.traineeRepositoryReader = traineeRepositoryReader;
    }

    @Override
    public Training map(final TrainingSeed seed) {
        return new Training(
                seed.id(),
                seed.createdAt(),
                seed.updatedAt(),
                seed.state(),
                this.fetchTrainer(seed),
                this.fetchTrainee(seed),
                seed.name(),
                seed.type(),
                seed.startedAt(),
                seed.finishedAt()
        );
    }

    private Trainer fetchTrainer(final TrainingSeed seed) {
        final Long id = seed.trainerId();
        return this.trainerRepositoryReader.find(id)
                .orElseThrow(() -> new NotFoundException("Trainer with id " + id + " not found"));
    }

    private Trainee fetchTrainee(final TrainingSeed seed) {
        final Long id = seed.traineeId();
        return this.traineeRepositoryReader.find(id)
                .orElseThrow(() -> new NotFoundException("Trainee with id " + id + " not found"));
    }

}
