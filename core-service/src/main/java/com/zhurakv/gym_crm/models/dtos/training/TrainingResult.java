package com.zhurakv.gym_crm.models.dtos.training;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.training.Training;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TrainingResult(
        @JsonProperty("entityResult")
        @NotNull EntityResult entityResult,
        @JsonProperty("trainerResult")
        @NotNull TrainerResult trainerResult,
        @JsonProperty("traineeResult")
        @NotNull TraineeResult traineeResult,
        @JsonProperty("name")
        @NotNull String name,
        @JsonProperty("type")
        @NotNull Specialization type,
        @JsonProperty("startedAt")
        @NotNull Instant startedAt,
        @JsonProperty("finishedAt")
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
