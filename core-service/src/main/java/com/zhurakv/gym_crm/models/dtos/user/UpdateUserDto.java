package com.zhurakv.gym_crm.models.dtos.user;

import jakarta.validation.constraints.NotNull;

public record UpdateUserDto(
    @NotNull Long id,
    @NotNull String firstName,
    @NotNull String lastName
) {}
