package com.zhurakv.gym_crm.core.models.dtos.trainer;

import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record FindFreeTrainersDto(
        @NotNull Specialization type,
        @NotNull Audience audience,
        @NotNull Instant startedAt,
        @NotNull Instant finishedAt
) {}
