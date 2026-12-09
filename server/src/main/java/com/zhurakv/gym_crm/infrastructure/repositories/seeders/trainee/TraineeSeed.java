package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainee;

import com.zhurakv.gym_crm.core.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TraineeSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull RecordState state,
        @NotNull Long userId
) {}
