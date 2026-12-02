package com.zhurakv.gym_crm.core.models.dtos.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record UserResult(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull String firstName,
        @NotNull String lastName,
        @NotNull String username,
        @NotNull User.UserStatus status
) {}
