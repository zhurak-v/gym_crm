package com.zhurakv.gym_crm.infrastructure.repositories.seeders.abonement;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record AbonementSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull Long traineeId,
        @NotNull Long membershipPlanId
) {}
