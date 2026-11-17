package com.zhurakv.gym_crm.infrastructure.repositories.seeders.profile;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;

public record ProfileSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull Long userId,
        @NotNull String firstName,
        @NotNull String lastName,
        String biography,
        LocalDate birthDate,
        String avatarUrl,
        String address
) {}
