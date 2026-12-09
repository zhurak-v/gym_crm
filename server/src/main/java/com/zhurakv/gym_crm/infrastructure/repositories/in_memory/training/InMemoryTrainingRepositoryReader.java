package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.training;

import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.repositories.training.TrainingRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public final class InMemoryTrainingRepositoryReader
        extends InMemoryRepositoryReader<Long, Training>
        implements TrainingRepositoryReader {

    public InMemoryTrainingRepositoryReader() {
        super(Long.class, Training.class);
    }

    @Override
    public List<Training> findByTrainee(final Long id) {
        return this.storage().values().stream()
                .filter(t -> t.trainee().id().equals(id))
                .toList();
    }

    @Override
    public List<Training> findByTrainer(final Long id) {
        return this.storage().values().stream()
                .filter(t -> t.trainer().id().equals(id))
                .toList();
    }

    @Override
    public List<Training> findByTrainerAndTrainee(final Long trainerId, final Long traineeId) {
        return this.storage().values().stream()
                .filter(t -> t.trainer().id().equals(trainerId) &&
                        t.trainee().id().equals(traineeId))
                .toList();
    }

}
