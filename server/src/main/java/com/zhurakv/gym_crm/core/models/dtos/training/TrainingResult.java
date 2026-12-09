package com.zhurakv.gym_crm.core.models.dtos.training;

import com.zhurakv.gym_crm.core.models.dtos.EntityResult;
import com.zhurakv.gym_crm.core.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.core.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TrainingResult(
        @NotNull EntityResult entityResult,
        @NotNull TrainerResult trainerResult,
        @NotNull TraineeResult traineeResult,
        @NotNull String name,
        @NotNull Specialization type,
        @NotNull Instant startedAt,
        @NotNull Instant finishedAt
) {
    public static TrainingResult of(final Training training) {
        return new TrainingResult(
                EntityResult.of(training),
                TrainerResult.of(training.trainer()),
                TraineeResult.of(training.trainee()),
                training.name(),
                training.type(),
                training.startedAt(),
                training.finishedAt()
        );
    }
}
