package com.zhurakv.gym_crm.infrastructure.repositories.seeders.training;

import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TrainingSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull RecordState state,
        @NotNull Long trainerId,
        @NotNull Long traineeId,
        @NotNull String name,
        @NotNull Specialization type,
        @NotNull Instant startedAt,
        Instant finishedAt
) {}
