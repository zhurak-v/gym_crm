package com.zhurakv.gym_crm.infrastructure.repositories.seeders.trainee;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TraineeSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull Long userId
) {}
