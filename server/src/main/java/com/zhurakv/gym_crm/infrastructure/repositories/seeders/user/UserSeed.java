package com.zhurakv.gym_crm.infrastructure.repositories.seeders.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record UserSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull RecordState state,
        @NotNull String firstName,
        @NotNull String lastName,
        @NotNull String username,
        @NotNull String password,
        @NotNull User.UserStatus status
) {}
