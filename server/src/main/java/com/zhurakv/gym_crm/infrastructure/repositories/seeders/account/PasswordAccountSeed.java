package com.zhurakv.gym_crm.infrastructure.repositories.seeders.account;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record PasswordAccountSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull Long accountId,
        @NotNull String password
) {}
