package com.zhurakv.gym_crm.infrastructure.repositories.seeders.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Set;

public record UserSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull User.UserStatus status,
        @NotNull Set<String> roles
) {}
