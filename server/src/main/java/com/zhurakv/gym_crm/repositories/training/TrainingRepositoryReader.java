package com.zhurakv.gym_crm.repositories.training;

import com.zhurakv.gym_crm.models.entities.training.Training;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface TrainingRepositoryReader extends RepositoryReader<Long, Training> {

    @NotNull
    List<Training> findByTrainee(@NotNull final Long id);

    @NotNull
    List<Training> findByTrainer(@NotNull final Long id);

    @NotNull
    List<Training> findByTrainerAndTrainee(@NotNull final Long trainerId, @NotNull final Long traineeId);

}
