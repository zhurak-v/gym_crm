package com.zhurakv.gym_crm.models.dtos.training;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateTrainingDto(
    @JsonProperty("trainerId")
    @NotNull Long trainerId,
    @JsonProperty("traineeId")
    @NotNull Long traineeId,
    @JsonProperty("name")
    @NotNull String name,
    @JsonProperty("type")
    @NotNull Specialization type,
    @JsonProperty("startedAt")
    @NotNull Instant startedAt,
    @JsonProperty("finishedAt")
    @NotNull Instant finishedAt
) {}
