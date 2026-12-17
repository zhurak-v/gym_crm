package com.zhurakv.gym_crm.controllers.training.dtos;

import com.zhurakv.gym_crm.controllers.common.TrainingTypeResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TrainingResponse(
        @JsonProperty("name") String name,
        @JsonProperty("date") LocalDate date,
        @JsonProperty("type") TrainingTypeResponse type,
        @JsonProperty("duration") long duration,
        @JsonProperty("trainerName") String trainerName,
        @JsonProperty("traineeName") String traineeName
) {

    public static TrainingResponse ofTrainee(final TrainingResult training) {
        return of(training, fullName(training.trainerResult().userResult()), null);
    }

    public static TrainingResponse ofTrainer(final TrainingResult training) {
        return of(training, null, fullName(training.traineeResult().userResult()));
    }

    private static TrainingResponse of(final TrainingResult training, final String trainer, final String trainee) {
        return new TrainingResponse(
                training.name(),
                training.startedAt().atZone(ZoneOffset.UTC).toLocalDate(),
                TrainingTypeResponse.of(training.type()),
                Duration.between(training.startedAt(), training.finishedAt()).toMinutes(),
                trainer,
                trainee
        );
    }

    private static String fullName(final com.zhurakv.gym_crm.models.dtos.user.UserResult user) {
        return user.firstName() + " " + user.lastName();
    }

}
