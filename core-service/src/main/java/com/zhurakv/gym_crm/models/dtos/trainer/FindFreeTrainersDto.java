package com.zhurakv.gym_crm.models.dtos.trainer;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record FindFreeTrainersDto(
        @JsonProperty("type")
        @NotNull Specialization type,
        @JsonProperty("audience")
        @NotNull Audience audience,
        @JsonProperty("startedAt")
        @NotNull Instant startedAt,
        @JsonProperty("finishedAt")
        @NotNull Instant finishedAt
) {}
