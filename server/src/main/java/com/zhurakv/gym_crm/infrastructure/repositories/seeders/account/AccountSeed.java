package com.zhurakv.gym_crm.infrastructure.repositories.seeders.account;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record AccountSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull String providerId,
        boolean verified,
        @NotNull Long userId
) {}
