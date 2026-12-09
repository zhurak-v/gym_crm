package com.zhurakv.gym_crm.core.models.dtos.training;

import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateTrainingDto(
    @NotNull Long trainerId,
    @NotNull Long traineeId,
    @NotNull String name,
    @NotNull Specialization type,
    @NotNull Instant startedAt,
    @NotNull Instant finishedAt
) {}
