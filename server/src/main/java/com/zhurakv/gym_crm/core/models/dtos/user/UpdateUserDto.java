package com.zhurakv.gym_crm.core.models.dtos.user;

import jakarta.validation.constraints.NotNull;

public record UpdateUserDto(
    @NotNull Long id,
    @NotNull String firstName,
    @NotNull String lastName
) {}
