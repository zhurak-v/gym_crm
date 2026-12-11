package com.zhurakv.gym_crm.repositories.impl.seeders.training;

import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.record.RecordState;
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
