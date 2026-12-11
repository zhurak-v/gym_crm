package com.zhurakv.gym_crm.repositories.impl.seeders.trainee;

import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TraineeSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull RecordState state,
        @NotNull Long userId
) {}
