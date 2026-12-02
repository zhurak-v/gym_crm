package com.zhurakv.gym_crm.core.models.dtos.user;

import jakarta.validation.constraints.NotNull;

public record CreateUserDto(
    @NotNull String firstName,
    @NotNull String lastName,
    @NotNull String password
) {}