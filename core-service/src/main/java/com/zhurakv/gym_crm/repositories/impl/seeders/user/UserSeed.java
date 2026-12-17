package com.zhurakv.gym_crm.repositories.impl.seeders.user;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.record.RecordState;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

public record UserSeed(
        @NotNull Long id,
        @NotNull Instant createdAt,
        Instant updatedAt,
        @NotNull RecordState state,
        @NotNull String firstName,
        @NotNull String lastName,
        @NotNull String username,
        @NotNull String password,
        @NotNull User.UserStatus status,
        @NotNull Set<User.Role> roles,
        @NotNull LocalDate dateOfBirth,
        @NotNull String address
) {}
